import os
import re

def sanitize_filename(name):
    """
    Removes invalid characters from the string to make it safe for filenames.
    """
    return re.sub(r'[\\/*?:"<>|]', "", name).strip()

def rename_invoice(original_path, output_dir, data):
    """
    Renames the invoice based on extracted data and moves it to the output directory.
    Format: <CompanyName>_<Date>_<Amount>.pdf
    Returns the new file path.
    """
    company = sanitize_filename(data.get("Company Name", "Unknown"))
    date = sanitize_filename(data.get("Date", "Unknown"))
    amount = sanitize_filename(data.get("Amount", "Unknown"))
    
    # In case spaces are not desired or we want to normalize
    new_name = f"{company}_{date}_{amount}.pdf"
    new_path = os.path.join(output_dir, new_name)
    
    # Handle duplicate filenames
    counter = 1
    base_name, ext = os.path.splitext(new_name)
    while os.path.exists(new_path):
        new_name = f"{base_name}_{counter}{ext}"
        new_path = os.path.join(output_dir, new_name)
        counter += 1
        
    try:
        os.rename(original_path, new_path)
        return new_name
    except Exception as e:
        print(f"Error renaming {original_path} to {new_path}: {e}")
        return os.path.basename(original_path)
