import pandas as pd
import os

def export_to_excel(data_list, output_dir, filename="output.xlsx"):
    """
    Exports a list of dictionaries to an Excel file using pandas.
    data_list should contain dictionaries with keys: 
    File Name, Company Name, Invoice Number, Date, Amount
    """
    try:
        df = pd.DataFrame(data_list)
        
        # Ensure correct column order
        columns = ["File Name", "Company Name", "Invoice Number", "Date", "Amount"]
        # In case some columns are missing, we still ensure they exist
        for col in columns:
            if col not in df.columns:
                df[col] = "Unknown"
        df = df[columns]

        output_path = os.path.join(output_dir, filename)
        df.to_excel(output_path, index=False)
        return output_path
    except Exception as e:
        print(f"Error exporting to Excel: {e}")
        return None
