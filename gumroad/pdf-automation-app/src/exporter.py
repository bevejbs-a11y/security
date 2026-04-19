import pandas as pd
import os
import logging

logger = logging.getLogger(__name__)

def export_to_excel(data_list, output_dir, filename="report.xlsx"):
    """
    Exports the extracted data to an Excel file.
    """
    if not data_list:
        logger.warning("No data to export.")
        return None
        
    try:
        df = pd.DataFrame(data_list)
        
        # Ensure column order matches the specification
        columns = ["file", "company", "invoice_no", "date", "amount"]
        
        # In case some columns are missing from the data objects, add them as 'Unknown'
        for col in columns:
            if col not in df.columns:
                df[col] = "Unknown"
                
        df = df[columns]
        
        os.makedirs(output_dir, exist_ok=True)
        output_path = os.path.join(output_dir, filename)
        df.to_excel(output_path, index=False)
        logger.info(f"Excel report generated successfully at {output_path}")
        return output_path
    except Exception as e:
        logger.error(f"Failed to generate Excel report: {e}")
        return None
