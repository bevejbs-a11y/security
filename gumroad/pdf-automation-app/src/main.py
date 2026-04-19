import os
import logging
from src.processor import process_invoices

# Configure Logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s',
    handlers=[
        logging.StreamHandler(),
        logging.FileHandler("automation.log")
    ]
)

logger = logging.getLogger(__name__)

def main():
    base_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    input_dir = os.path.join(base_dir, "uploads")
    output_dir = os.path.join(base_dir, "outputs")
    
    # Ensure input and output directories exist
    os.makedirs(input_dir, exist_ok=True)
    os.makedirs(output_dir, exist_ok=True)
    
    logger.info("=== Starting PDF Invoice Automation Engine ===")
    logger.info(f"Input Directory: {input_dir}")
    logger.info(f"Output Directory: {output_dir}")
    
    process_invoices(input_dir, output_dir)
    
    logger.info("=== Engine Execution Finished ===")

if __name__ == "__main__":
    main()
