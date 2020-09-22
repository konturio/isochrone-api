drop function if exists public.st_triangulate2dz;

-- @ https://konturio.slack.com/archives/G01AYG9MLCE/p1600778868011700
-- Alex Kukhar  15:47
-- будем считать, что больше никогда не будет 2.5 ? И убрать create в https://gitlab.com/kontur-private/platform/isochrone-api/-/blob/develop/src/main/resources/changelog/v0/sql/ST_Triangulate2DZ.sql ?
-- Darafei Praliaskouski:house_with_garden:  15:48
-- давайте так
-- Alex Kukhar  15:48
-- ok

-- create or replace function public.st_triangulate2dz(geometry)
--   returns geometry as
-- '$libdir/postgis-2.5',
-- 'sfcgal_triangulate'
--   language c
--   immutable
--   strict
--   cost 100;
