---------new enums
create type osrm_profile as enum ('foot', 'bicycle', 'car', 'emergency', 'motorbike');
create type iso_mode as enum ('time', 'distance');

----------user points
--constraint by (geom)
drop index user_points_geom;

--add new columns
alter table user_points
add column profile osrm_profile default 'foot'::osrm_profile not null,
    add column minutes integer default 120 not null, --isochroneTimeLimitSeconds=7200
    add column reversed boolean default false not null;

--add new composite unique index
alter table user_points --TODO test insert
    add constraint user_points_comp_key
    unique (geom, profile, minutes, reversed);

------------isochrones
--constraint by (points,shape)
drop index isochrones_points_shape;

--constraint by (points)
drop index isochrones_points;

--add new columns
alter table isochrones
    drop column calculation_mode,
    drop column columndirection,
    add column iso iso_mode default 'time'::iso_mode not null,  --todo should it also be added to user_points - no, as spanning_tree is limited by distance -- but it is has time_limit (minutes) ?
    add column profile osrm_profile default 'foot'::osrm_profile not null,
    add column minutes integer default 120 not null, --isochroneTimeLimitSeconds=7200
    add column reversed boolean default false not null;

--composite unique index
alter table isochrones --TODO test insert
    add constraint isochrones_comp_key
        unique (points, shape, iso, profile, minutes, reversed);