import unittest
from src.extractor import extract_invoice_data

class TestExtractor(unittest.TestCase):
    
    def test_invoice_format_1(self):
        mock_text = """
        ACME Corp
        123 Business Rd.
        Invoice No: INV-1002
        Date: 15/04/2023
        Subtotal: $1,000.00
        Tax: $500.00
        Grand Total: $1,500.00
        """
        data = extract_invoice_data(text_content=mock_text)
        self.assertEqual(data["company"], "ACME Corp")
        self.assertEqual(data["invoice_no"], "INV-1002")
        self.assertEqual(data["date"], "15/04/2023")
        self.assertEqual(data["amount"], "1,500.00")

    def test_invoice_format_2(self):
        mock_text = """
        Tech Solutions LLC
        456 Innovation Blvd.
        Bill No: 998877
        Billing Date: 2023-10-05
        Items...
        Total: €250.50
        """
        data = extract_invoice_data(text_content=mock_text)
        self.assertEqual(data["company"], "Tech Solutions LLC")
        self.assertEqual(data["invoice_no"], "998877")
        self.assertEqual(data["date"], "2023-10-05")
        self.assertEqual(data["amount"], "250.50")
        
    def test_missing_fields_fallback(self):
        mock_text = """
        Unknown Business
        Here is a list of things.
        INV-5544
        12 Jan 2024
        Please pay ₹ 12,345.67
        """
        data = extract_invoice_data(text_content=mock_text)
        self.assertEqual(data["company"], "Unknown Business")
        self.assertEqual(data["invoice_no"], "INV-5544")
        self.assertEqual(data["date"], "12 Jan 2024")
        self.assertEqual(data["amount"], "12,345.67")

if __name__ == '__main__':
    unittest.main()
