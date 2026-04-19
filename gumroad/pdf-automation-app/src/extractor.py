import pdfplumber
import re
import logging
import os

logger = logging.getLogger(__name__)

def extract_invoice_data(pdf_path=None, text_content=None):
    """
    Intelligently extracts invoice details from a given PDF file or raw text.
    Returns a dictionary with keys: file, company, invoice_no, date, amount
    """
    data = {
        "file": os.path.basename(pdf_path) if pdf_path else "mock_text.pdf",
        "company": "Unknown",
        "invoice_no": "Unknown",
        "date": "Unknown",
        "amount": "Unknown"
    }

    text = ""
    if text_content:
        text = text_content
    elif pdf_path:
        try:
            with pdfplumber.open(pdf_path) as pdf:
                for page in pdf.pages:
                    extracted_text = page.extract_text()
                    if extracted_text:
                        text += extracted_text + "\n"
        except Exception as e:
            logger.error(f"Failed to read PDF {pdf_path}: {e}")
            return data
            
    if not text.strip():
        logger.warning(f"No text found in {data['file']}")
        return data

    lines = [line.strip() for line in text.split("\n") if line.strip()]

    # 1. Company Name (Top 5 lines)
    # Exclude common non-company words
    ignore_words = r'^(invoice|bill to|date|amount|total|page|tax|receipt|ship to|customer|order)'
    for line in lines[:5]:
        if not re.match(ignore_words, line, re.IGNORECASE):
            # Also ensure it's not a date or amount or invoice number line
            if not re.search(r'\d{2,}', line):
                data["company"] = line
                break

    # 2. Invoice Number
    # Strategies: "Invoice No", "Invoice #", "Bill No", "Invoice Number"
    inv_patterns = [
        r'(?i)(?:invoice\s*no\.?|invoice\s*#|bill\s*no\.?|invoice\s*number)\s*[:\-]?\s*([A-Z0-9\-\_]+)',
        r'(?i)^INV[:\-]?\s*([A-Z0-9\-\_]+)',
        r'(?i)Invoice\s*[:\-]?\s*([A-Z0-9\-\_]+)',
        r'(?i)\b(INV-[A-Z0-9\-\_]+)\b'
    ]
    for pattern in inv_patterns:
        match = re.search(pattern, text)
        if match:
            data["invoice_no"] = match.group(1).strip()
            break

    # 3. Date
    # Strategies: DD/MM/YYYY, YYYY-MM-DD, DD Month YYYY, MM/DD/YYYY
    date_patterns = [
        r'(?i)(?:date|invoice date|billing date)\s*[:\-]?\s*(\d{1,2}[/\-\.]\d{1,2}[/\-\.]\d{4})',
        r'(?i)(?:date|invoice date|billing date)\s*[:\-]?\s*(\d{4}[/\-\.]\d{1,2}[/\-\.]\d{1,2})',
        r'(?i)(?:date|invoice date|billing date)\s*[:\-]?\s*(\d{1,2}\s+(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\s+\d{4})',
        r'(?i)(?:date|invoice date|billing date)\s*[:\-]?\s*([A-Z][a-z]+\s+\d{1,2},\s+\d{4})'
    ]
    for pattern in date_patterns:
        match = re.search(pattern, text)
        if match:
            data["date"] = match.group(1).strip()
            break
            
    # Fallback for date if keyword "Date" is missing but a date format exists near the top
    if data["date"] == "Unknown":
        fallback_match = re.search(r'(\d{1,2}[/\-\.]\d{1,2}[/\-\.]\d{4}|\d{4}[/\-\.]\d{1,2}[/\-\.]\d{1,2}|\d{1,2}\s+(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\s+\d{4})', "\n".join(lines[:10]), re.IGNORECASE)
        if fallback_match:
            data["date"] = fallback_match.group(1).strip()

    # 4. Amount
    # Strategies: "Total", "Grand Total", Currency symbols (₹, $, €, £)
    amount_patterns = [
        r'(?i)(?:grand total|total amount|amount due|balance due)\s*[:\-]?\s*(?:USD|EUR|GBP|INR|₹|\$|€|£)?\s*([\d\,\.]+\.\d{2})',
        r'(?i)(?:total)\s*[:\-]?\s*(?:USD|EUR|GBP|INR|₹|\$|€|£)?\s*([\d\,\.]+\.\d{2})'
    ]
    for pattern in amount_patterns:
        match = re.search(pattern, text)
        if match:
            data["amount"] = match.group(1).strip()
            break
            
    # Fallback for amount: look for the largest currency value
    if data["amount"] == "Unknown":
        currency_matches = re.findall(r'(?:₹|\$|€|£)\s*([\d\,\.]+\.\d{2})', text)
        if currency_matches:
            # Clean commas and parse to float to find max
            try:
                floats = [float(val.replace(',', '')) for val in currency_matches]
                max_val = max(floats)
                # Format back to string with commas
                data["amount"] = f"{max_val:,.2f}"
            except ValueError:
                data["amount"] = currency_matches[-1]

    return data
