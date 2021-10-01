---------new enums
create type osrm_profile as enum ('foot', 'bicycle', 'car', 'emergency', 'motorbike');
create type iso_mode as enum ('time', 'distance');

----------user points
--constraint by (geom)
drop index if exists user_points_geom;

--add new columns
alter table user_points
add column profile osrm_profile default 'foot'::osrm_profile not null,
    add column reversed boolean default false not null;

--add new composite unique index
alter table user_points --TODO test insert
    add constraint user_points_comp_key
    unique (geom, profile, reversed);

------------isochrones
--constraint by (points,shape)
drop index if exists isochrones_points_shape;

--constraint by (points)
drop index if exists isochrones_points;

--add new columns
alter table isochrones
    drop column if exists calculation_mode,
    drop column if exists columndirection,
    add column iso iso_mode default 'time'::iso_mode not null,  --todo should it also be added to user_points - no, as spanning_tree is limited by distance -- but it is has time_limit (minutes) ?
    add column profile osrm_profile default 'foot'::osrm_profile not null,
    add column reversed boolean default false not null;

--composite unique index
alter table isochrones --TODO test insert
    add constraint isochrones_comp_key
        unique (points, shape, iso, profile, reversed);