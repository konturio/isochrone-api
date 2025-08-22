# Routing Design Notes

# Routing Engine Design Notes

## Architecture

## Next Steps
* ===== User Stories =====**

0\. Routing API (Wrapper)

1\. Embedded applications routing

1.5. Routes panel in Disaster Ninja and embedded apps

2\. Disaster Ninja routing for Locator MVP

2.5 Internal OSRM - car

3\. PgRouting database in k8s

2.6 Internal OSRM - all the rest profiles

3.1. Isochrone API on prod

3.2. Isochrones for users? (or for other platform apps)
* === 0. Routing API (Wrapper) ===**

Routing API requiring JWT auth should be created and provide the following interface:

\- BuildRoute (GeoJSON.Point userPoint, List<GeoJSON.Feature> layerFeatures, ToFrom routingDirection, Profile routingProfile, Sorting closestOrFastest)

It should build routes between userPoint and all layerFeatures taking into account provided params.

Profile: 'car' for MVP, later one of (car, walking, bicycle, motorcycle, emergency) or other supported routing profiles

Sorting: enum (closest, fastest)

It should return list of routes between userPoint and layerFeatures consisting of: { featureId, distance, time, route(GeoJSON) }
* === 1. Embedded applications routing ===**

Anonymous user of an embedded application should be able to get routes from any map point to features provided by the app feature layer.

Route to the closest feature should be displayed on the map

\- Feature layer is configured at embedded app level by app owner

\- Routing is configured at embedded app level by app owner:

  - Feature Layer ID

  - Routing direction: To/From layer features

  - OSRM profile (car / emergency / walking / etc)

  - Routes sorting (time / distance)
* === 1.5. Routes panel in Disaster Ninja and embedded apps ===**

Once a user clicks the map, a separate panel should appear containing the features provided by the app sorted by the accessibility (either by route time or distance - as configured by app owner) and displaying basic params: (time, distance).
* === 2. Disaster Ninja routing for Locator MVP ===**

Given User is logged in to DN,

User should be able to select a point layer containing the features to be routed to/from,

User should be able to enable the routing mode and configure routing params: OSRM profile, from/to, Sorting (time / distance),

When such layer is chosen and routing mode is enabled and user clicks a random point on the map,

Then routes are calculated for all features of the chosen layer that are within some limit (? - limit somehow so that we don't calculate routes to literally all layer features).

Then closest route is displayed on the map (same as in US#1) and features are displayed in panel (same as in US#1.5)
* === 2.5 Internal OSRM - car ===**

OSRM should be setup in our k8s cluster for a single profile (car).

A pipeline for creating OSRM should be implemented:

\- Download OSM PBF file

\- Download and apply OSM updates to PBF

\- Build and deploy OSRM container to k8s

Configure the Routing API to use the created car OSRM service.
* === 3. PgRouting database in k8s ===**

A PostgreSQL database with PostGIS and PgRouting should be created in k8s cluster.

Data pipeline (osm_road_segments) should be moved from geocint to a separate pipeline (preferably run in k8s).
* === 2.6 Internal OSRM - all the rest profiles ===**

Should be done after some beta testing of the car OSRM.

OSRM for all the rest profiles should be setup in our k8s cluster. Configure Routing API to use the internal OSRM services.
* === 3.1. Isochrone API on prod ===**

Pre-requisites: PostgreSQL with PostGIS and PgRouting in k8s.

Isochrone API should be moved into k8s with all required tables.

Compare OSRM/PgRouting/Valhalla

|     |     |     |
| --- | --- | --- |
| Router | Input data | Output data |
| [Valhalla](https://valhalla.readthedocs.io/en/latest/api/turn-by-turn/api-reference/ "https://valhalla.readthedocs.io/en/latest/api/turn-by-turn/api-reference/") | {"locations":\[{"lat":42.358528,"lon":-83.271400,"street":"Appleton"},{"lat":42.996613,"lon":-78.749855,"street":"Ranch Trail"}\],"costing":"auto","costing_options":{"auto":{"country_crossing_penalty":2000.0}},"units":"miles","id":"my_work_route"}     **locations** - an ordered list of two or more locations within a JSON array Locations are visited in the order specified street - optional, to improve navigation **costing** - auto/bicycle/bus/multimodal (profile) **costing_options** - options that can be adjusted to develop the route path (for example country_crossing_penalty = 2000 sec) **units -** mile/km(default) **id** - name your route request. If id is specified, the naming will be sent thru to the response.  **Matrix API** (one-to-many) localhost:8002/sources_to_targets?json={"sources":\[{"lat":40.744014,"lon":-73.990508}\],"targets":\[{"lat":40.744014,"lon":-73.990508},{"lat":40.739735,"lon":-73.979713},{"lat":40.752522,"lon":-73.985015},{"lat":40.750117,"lon":-73.983704},{"lat":40.750552,"lon":-73.993519}\],"costing":"pedestrian"}&id=ManyToMany_NYC_work_dinner | **trip** - general info about trip (status, units, id, location (the same as input data), language, list of legs) **trip legs** - the same data as for trip and shape (polyline) **maneuvers** - instruction |
| [OSRM](http://project-osrm.org/docs/v5.5.1/api/#services "http://project-osrm.org/docs/v5.5.1/api/#services") | **Profile** - driving (public),~~ car, bike, foot~~ Services: **Route (**finds the fastest route between coordinates in the supplied order**)** Request: curl 'http://router.project-osrm.org/route/v1/driving/13.388860,52.517037;13.397634,52.529407;13.428555,52.523219?overview=false'  | "waypoints":\[{"hint":"QB6ahVhCl4AYAAAABQAAAAAAAAAgAAAASjFaQdLNK0AAAAA                                              
AsPePQQwAAAADAAAAAAAAABAAAACM6QAA_kvMAKlYIQM8TMwArVghAwAA7wqyzBnF","distance":4.                                              
231666,"location":\[13.388798,52.517033\],"name":"Friedrichstraße"},{"hint":"yTgXg                                              
KMtpIUGAAAACgAAAAAAAAB2AAAAW7-PQOKcyEAAAAAApq6DQgYAAAAKAAAAAAAAAHYAAACM6QAAf27MA                                              
BiJIQOCbswA_4ghAwAAXwWyzBnF","distance":2.789393,"location":\[13.397631,52.529432                                              
\],"name":"Torstraße"},{"hint":"IDgXgP___38fAAAAUQAAACYAAAAeAAAAsowKQkpQX0Lx6yZCv                                              
sQGQh8AAABRAAAAJgAAAB4AAACM6QAASufMAOdwIQNL58wA03AhAwMAvxCyzBnF","distance":2.22                                              
6595,"location":\[13.428554,52.523239\],"name":"Platz der Vereinten Nationen"}\],"r                                              
outes":\[{"legs":\[{"steps":\[\],"weight":254.8,"distance":1884.7,"summary":"","dura                                              
tion":253.6},{"steps":\[\],"weight":363.5,"distance":2839.1,"summary":"","duration                                              
":363.5}\],"weight_name":"routability","weight":618.3,"distance":4723.8,"duration                                              
":617.1}\]}                                                                                                        
 **Waypoint object** - object used to describe waypoint on a route {
   "hint" : "KSoKADRYroqUBAEAEAAAABkAAAAGAAAAAAAAABhnCQCLtwAA_0vMAKlYIQM8TMwArVghAwEAAQH1a66g",
   "distance" : 4.152629,
   "name" : "Friedrichstraße",
   "location" : \[
      13.388799,
      52.517033
   \]
} **Route object**- represents a route through (potentially multiple) waypoints {
  "distance": 90.0,
  "duration": 300.0,
  "geometry": {"type": "LineString", "coordinates": \[\[120.0, 10.0\], \[120.1, 10.0\], \[120.2, 10.0\], \[120.3, 10.0\]\]},
  "legs": \[
    {
      "distance": 30.0,
      "duration": 100.0,
      "steps": \[\]
    },
    {
      "distance": 60.0,
      "duration": 200.0,
      "steps": \[\]
    }
  \]
}  |
|  | **Table** (computes the duration of the fastest route between all pairs of supplied coordinates) Request: curl 'http://router.project-osrm.org/table/v1/driving/13.388860,52.517037;13.397634,52.529407;13.428555,52.523219'  | {"code":"Ok","durations":\[\[0,253.6,384.4\],\[260.1
,0,363.5\],\[354.5,301.1,0\]\],"sources":\[{"hint":"QB6ahVhCl4AYAAAABQAAAAAAAAAgAAAASjFaQdLNK0AAAAAAsPePQQwAAAADAAAAAAAAABAAAACM6QA
A_kvMAKlYIQM8TMwArVghAwAA7wqyzBnF","distance":4.231666,"location":\[13.388798,52.517033\],"name":"Friedrichstraße"},{"hint":"yTg
XgKMtpIUGAAAACgAAAAAAAAB2AAAAW7-PQOKcyEAAAAAApq6DQgYAAAAKAAAAAAAAAHYAAACM6QAAf27MABiJIQOCbswA_4ghAwAAXwWyzBnF","distance":2.78
9393,"location":\[13.397631,52.529432\],"name":"Torstraße"},{"hint":"IDgXgP___38fAAAAUQAAACYAAAAeAAAAsowKQkpQX0Lx6yZCvsQGQh8AAAB
RAAAAJgAAAB4AAACM6QAASufMAOdwIQNL58wA03AhAwMAvxCyzBnF","distance":2.226595,"location":\[13.428554,52.523239\],"name":"Platz der 
Vereinten Nationen"}\],"destinations":\[{"hint":"QB6ahVhCl4AYAAAABQAAAAAAAAAgAAAASjFaQdLNK0AAAAAAsPePQQwAAAADAAAAAAAAABAAAACM6QA
A_kvMAKlYIQM8TMwArVghAwAA7wqyzBnF","distance":4.231666,"location":\[13.388798,52.517033\],"name":"Friedrichstraße"},{"hint":"yTg
XgKMtpIUGAAAACgAAAAAAAAB2AAAAW7-PQOKcyEAAAAAApq6DQgYAAAAKAAAAAAAAAHYAAACM6QAAf27MABiJIQOCbswA_4ghAwAAXwWyzBnF","distance":2.78
9393,"location":\[13.397631,52.529432\],"name":"Torstraße"},{"hint":"IDgXgP___38fAAAAUQAAACYAAAAeAAAAsowKQkpQX0Lx6yZCvsQGQh8AAAB
RAAAAJgAAAB4AAACM6QAASufMAOdwIQNL58wA03AhAwMAvxCyzBnF","distance":2.226595,"location":\[13.428554,52.523239\],"name":"Platz der 
Vereinten Nationen"}\]}   
  **durations** - matrix of durations between all pairs of supplied coordinates                                            **sources -** position in the street network for source point (Waypoint object for source points) **destinations** - position in the street network for the destination point (Waypoint object for source points)   |
|  | **Match (**Map matching matches/snaps given GPS points to the road network in the most plausible way**)** Request: $ curl 'http://router.project-osrm.org/match/v1/driving/13.388860,52.517037;13.397634,52.529407;13.428555,52.523219' | Response: {"code":"Ok","tracepoints":\[{"alternatives_count":0,"location":\[13.388798,52.517033\],"distance":4.231666,"hint":"y8YkCQI-5YAYAAAABQAAAAAAAAAgAAAASjFaQdLNK0AAAAAAsPePQQwAAAADAAAAAAAAABAAAACq6QAA_kvMAKlYIQM8TMwArVghAwAA7wruWDzl","name":"Friedrichstra?e","matchings_index":0,"waypoint_index":0},{"alternatives_count":0,"location":\[13.397631,52.529432\],"distance":2.789393,"hint":"bMUjgD4WKgkGAAAACgAAAAAAAAB2AAAAW7-PQOKcyEAAAAAApq6DQgYAAAAKAAAAAAAAAHYAAACq6QAAf27MABiJIQOCbswA_4ghAwAAXwXuWDzl","name":"Torstra?e","matchings_index":0,"waypoint_index":1},{"alternatives_count":0,"location":\[13.428554,52.523239\],"distance":2.226595,"hint":"EMIjgP___38fAAAAUQAAACYAAAAeAAAAsowKQkpQX0Lx6yZCvsQGQh8AAABRAAAAJgAAAB4AAACq6QAASufMAOdwIQNL58wA03AhAwMAvxDuWDzl","name":"Platz der Vereinten Nationen","matchings_index":0,"waypoint_index":2}\],"matchings":\[{"duration":617.1,"distance":4723.8,"weight":618.3,"geometry":"mfp_I__vpAqJ\`@wUrCa\\\\dCgGig@{DwWq@cf@lG{m@bDiQrCkGqImHu@cY\`CcP@sDb@e@hD_LjKkRt@InHpCD\`F","confidence":0.000059,"weight_name":"routability","legs":\[{"steps":\[\],"weight":254.8,"distance":1884.7,"summary":"","duration":253.6},{"steps":\[\],"weight":363.5,"distance":2839.1,"summary":"","duration":363.5}\]}\]} **tracepoints -**  **matchings -**  |
|  | **Trip** (solves the Traveling Salesman Problem using a greedy heuristic (farthest-insertion algorithm))  **Request:** curl 'http://router.project-osrm.org/trip/v1/driving/13.388860,52.517037;13.397634,52.529407;13.428555,52.523219' | Response: {"code":"Ok","waypoints":\[{"waypoint_index":0,"trips_index":0,"hint":"y8YkiQI-5YAYAAAABQAAAAAAAAAgAAAASjFaQdLNK0AAAAAAsPePQQwAAAADAAAAAAAAABAAAACq6QAA_kvMAKlYIQM8TMwArVghAwAA7wruWDzl","distance":4.231666,"location":\[13.388798,52.517033\],"name":"Friedrichstra?e"},{"waypoint_index":2,"trips_index":0,"hint":"bMUjgD4WKokGAAAACgAAAAAAAAB2AAAAW7-PQOKcyEAAAAAApq6DQgYAAAAKAAAAAAAAAHYAAACq6QAAf27MABiJIQOCbswA_4ghAwAAXwXuWDzl","distance":2.789393,"location":\[13.397631,52.529432\],"name":"Torstra?e"},{"waypoint_index":1,"trips_index":0,"hint":"EMIjgP___38fAAAAUQAAACYAAAAeAAAAsowKQkpQX0Lx6yZCvsQGQh8AAABRAAAAJgAAAB4AAACq6QAASufMAOdwIQNL58wA03AhAwMAvxDuWDzl","distance":2.226595,"location":\[13.428554,52.523239\],"name":"Platz der Vereinten Nationen"}\],"trips":\[{"legs":\[{"steps":\[\],"weight":386.2,"distance":3795,"summary":"","duration":384.4},{"steps":\[\],"weight":301.1,"distance":2286.8,"summary":"","duration":301.1},{"steps":\[\],"weight":261.3,"distance":1900.4,"summary":"","duration":260.1}\],"weight_name":"routability","geometry":"mfp_I__vpAb@EwCc\~@iA{GcC_JqCiIyR_f@iF{JcRoVqImHs@}Y\~BiO@sDb@e@hD_LnJqQn@c@pIpCD\`FB\~MqAlIqHrX_Mf\_@eF\|WgGtn@HxJh@nDb@\~RzDvWlGxh@d\~@kJ","weight":948.6,"distance":7982.2,"duration":945.6}\]} **waypoints -**  **trips** -  |
| [PgRouting](https://pgrouting.org/index.html "https://pgrouting.org/index.html") |  |  |

