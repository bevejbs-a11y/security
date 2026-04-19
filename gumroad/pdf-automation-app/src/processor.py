import os
import shutil
import re
import logging
from src.extractor import extract_invoice_data
from src.exporter import export_to_excel

logger = logging.getLogger(__name__)

def sanitize_filename(name):
    """
    Removes invalid characters from the string to make it safe for filenames.
    """
    return re.sub(r'[\\/*?:"<>|]', "", name).strip()

def process_invoices(input_dir, output_dir):
    """
    Batch processes all PDFs in the input_dir.
    Extracts data, renames files, and exports to Excel.
    """
    os.makedirs(output_dir, exist_ok=True)
    processed_data = []
    
    pdf_files = [f for f in os.listdir(input_dir) if f.lower().endswith('.pdf')]
    
    if not pdf_files:
        logger.warning(f"No PDF files found in {input_dir}")
        return
        
    logger.info(f"Found {len(pdf_files)} PDF(s) to process.")
    
    for filename in pdf_files:
        file_path = os.path.join(input_dir, filename)
        logger.info(f"Processing: {filename}")
        
        # 1. Extract Data
        data = extract_invoice_data(pdf_path=file_path)
        
        # 2. Log confidence/missing fields
        missing_fields = [k for k, v in data.items() if v == "Unknown"]
        if missing_fields:
            logger.warning(f"  Missing fields in {filename}: {', '.join(missing_fields)}")
        else:
            logger.info(f"  Successfully extracted all fields for {filename}")
        
        # 3. Rename File logic
        company = sanitize_filename(data["company"])
        date = sanitize_filename(data["date"])
        amount = sanitize_filename(data["amount"])
        
        new_filename = f"{company}_{date}_{amount}.pdf"
        new_path = os.path.join(output_dir, new_filename)
        
        # Handle duplicates
        counter = 1
        base_name, ext = os.path.splitext(new_filename)
        while os.path.exists(new_path):
            new_filename = f"{base_name}_{counter}{ext}"
            new_path = os.path.join(output_dir, new_filename)
            counter += 1
        
        try:
            shutil.copy2(file_path, new_path)
            logger.info(f"  Saved as: {new_filename}")
        except Exception as e:
            logger.error(f"  Failed to save renamed file for {filename}: {e}")
            new_filename = filename
        
        # Keep track of renamed file for the Excel report
        data["file"] = new_filename
        processed_data.append(data)
        
    # 4. Export to Excel
    if processed_data:
        export_to_excel(processed_data, output_dir, "invoice_report.xlsx")
    
    logger.info("Batch processing completed.")
