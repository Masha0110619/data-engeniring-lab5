
CREATE SCHEMA IF NOT EXISTS db;

USE db;

CREATE TABLE IF NOT EXISTS divvy_trips (
                                           trip_id          VARCHAR,
                                           start_time       VARCHAR,
                                           end_time         VARCHAR,
                                           bikeid           VARCHAR,
                                           tripduration     DOUBLE,
                                           from_station_id  VARCHAR,
                                           from_station_name VARCHAR,
                                           to_station_id    VARCHAR,
                                           to_station_name  VARCHAR,
                                           usertype         VARCHAR,
                                           gender           VARCHAR,
                                           birthyear        VARCHAR,
                                           trip_date        VARCHAR
)
    WITH (
        partitioning = ARRAY['trip_date']
        );

CREATE TABLE IF NOT EXISTS stats_avg_duration (
                                                  trip_date    VARCHAR,
                                                  avg_duration DOUBLE,
                                                  trip_count   BIGINT
);

CREATE TABLE IF NOT EXISTS stats_trip_count (
                                                trip_date  VARCHAR,
                                                trip_count BIGINT
);


CREATE TABLE IF NOT EXISTS stats_top_station (
                                                 trip_date   VARCHAR,
                                                 top_station VARCHAR,
                                                 trip_count  BIGINT
);

CREATE TABLE IF NOT EXISTS stats_top3_stations (
                                                   trip_date     VARCHAR,
                                                   top3_stations VARCHAR
);


INSERT INTO divvy_trips VALUES
                            ('25223640', '2019-10-01 00:01:39', '2019-10-01 00:17:20', '2215', 940.0,
                             '20', 'Sheffield Ave & Kingsbury St', '309', 'Leavitt St & Armitage Ave',
                             'Subscriber', 'Male', '1987', '2019-10-01'),
                            ('25223641', '2019-10-01 00:02:16', '2019-10-01 00:06:34', '6328', 258.0,
                             '19', 'Throop (Loomis) St & Taylor St', '241', 'Morgan St & Polk St',
                             'Subscriber', 'Male', '1998', '2019-10-01'),
                            ('25223642', '2019-10-01 00:04:32', '2019-10-01 00:18:43', '3003', 850.0,
                             '84', 'Milwaukee Ave & Grand Ave', '199', 'Wabash Ave & Grand Ave',
                             'Subscriber', 'Female', '1991', '2019-10-01');

INSERT INTO stats_avg_duration VALUES
    ('2019-10-01', 682.67, 3);

INSERT INTO stats_trip_count VALUES
    ('2019-10-01', 3);

INSERT INTO stats_top_station VALUES
    ('2019-10-01', 'Sheffield Ave & Kingsbury St', 1);

INSERT INTO stats_top3_stations VALUES
    ('2019-10-01', '["Sheffield Ave & Kingsbury St (2 trips)","Milwaukee Ave & Grand Ave (2 trips)","Leavitt St & Armitage Ave (1 trips)"]');


SELECT * FROM divvy_trips;
SELECT * FROM stats_avg_duration;
SELECT * FROM stats_trip_count;
SELECT * FROM stats_top_station;
SELECT * FROM stats_top3_stations;

SELECT * FROM "divvy_trips$snapshots";