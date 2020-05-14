import csv

def write_results_to_csv_file(filename, data):
    columns = ["id", "endpoint", "response_time"]
    with open(filename, 'w') as csvfile:
        # creating a csv dict writer object
        writer = csv.DictWriter(csvfile, fieldnames=columns)
        # writing headers (field names)
        writer.writeheader()
        # writing data rows
        writer.writerows(data)

