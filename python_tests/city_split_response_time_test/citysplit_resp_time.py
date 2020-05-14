import json
import time
from datetime import datetime
import requests
from city_split_response_time_test.db_connection import DbConnection
from city_split_response_time_test.csv_writer import write_results_to_csv_file

base_url = "http://192.168.1.201"
headers = {"Content-Type": "application/json"}

point = {"points": "POINT(34.815395142 32.077575656)"}
wkb_point = {"shape": "", "points": "POINT(34.815395142 32.077575656)"}

points_endpoint = "/isochrone/points"
wkb_endpoint = "/isochrone/points/wkb"

result_file_name = "results__" + datetime.now().strftime("%d_%m_%Y__%H_%M_%S") + ".csv"

result_data = []
attempts = 1

while attempts <= 3:
    point_done = False
    wkb_done = False
    point_status = False
    wkb_status_code = False
    isochrone_id = None

    start = time.time()

    while not point_status or wkb_status_code != 200:

        attempt_data = {"id": str(attempts),
                        "endpoint": None,
                        "response_time": None}

        if not point_status:
            response_point = requests.put(base_url + points_endpoint, data=json.dumps(point), headers=headers)
            point_status = response_point.json()["status"]
        if point_status and not point_done:
            point_end = time.time()
            point_response_time = point_end - start

            attempt_data["endpoint"] = points_endpoint
            attempt_data["response_time"] = (round(point_response_time, 2))
            result_data.append(attempt_data)

            print("\nPOINT status true returned in : {}".format(point_response_time))
            print(str(response_point.json()))
            isochrone_id = response_point.json()["id"]
            point_done = True

        if wkb_status_code != 200:
            response_wkb = requests.put(base_url + wkb_endpoint, data=json.dumps(wkb_point), headers=headers)
            wkb_status_code = response_wkb.status_code

        if wkb_status_code == 200 and not wkb_done:
            wkb_end = time.time()
            wkb_response_time = wkb_end - start

            attempt_data["endpoint"] = wkb_endpoint
            attempt_data["response_time"] = (round(wkb_response_time, 2))
            result_data.append(attempt_data)

            print("\nPOINT wkb 200 returned in : {}".format(wkb_response_time))
            wkb_done = True

    clear_db_queries = (
            "delete from isochrone_voronoi where isochrone_id = '{}'::uuid;".format(isochrone_id),
            "delete from spanning_tree where point_id in (select id from user_points where st_intersects(geom, (select points from isochrones where id = '{}'::uuid)));".format(isochrone_id),
            "delete from user_points where st_intersects(geom, (select points from isochrones where id = '{}'::uuid));".format(isochrone_id),
            "delete from isochrone_areas where isochrone_id = '{}'::uuid;".format(isochrone_id),
            "delete from isochrones where id = '{}'::uuid;".format(isochrone_id))

    db = DbConnection()
    db.execute_sql_queries(clear_db_queries)

    attempts += 1

print(str(result_data))

write_results_to_csv_file(result_file_name, result_data)



# delete from isochrone_voronoi where isochrone_id = '617cea70-f5a8-49f3-951b-7dc9b696e157'::uuid;
# delete from spanning_tree where point_id in (select id from user_points where st_intersects(geom, (select points from isochrones where id = '617cea70-f5a8-49f3-951b-7dc9b696e157'::uuid)));
# delete from user_points where st_intersects(geom, (select points from isochrones where id = '617cea70-f5a8-49f3-951b-7dc9b696e157'::uuid));
# delete from isochrone_areas where isochrone_id = '617cea70-f5a8-49f3-951b-7dc9b696e157'::uuid;
# delete from isochrones where id = '617cea70-f5a8-49f3-951b-7dc9b696e157'::uuid;
