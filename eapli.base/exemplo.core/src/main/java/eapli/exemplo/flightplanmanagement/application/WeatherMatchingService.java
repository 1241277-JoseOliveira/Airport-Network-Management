package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.flightplanmanagement.domain.FlightLeg;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.FlightSegment;
import eapli.exemplo.flightplanmanagement.domain.WindCondition;
import eapli.exemplo.weathermanagement.domain.WindRecord;
import eapli.framework.validations.Preconditions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WeatherMatchingService {
    public Map<FlightSegment, WindCondition> match(FlightPlan plan, List<WindRecord> records)
    {
        Preconditions.nonNull(plan);
        Preconditions.nonNull(records);
        Preconditions.nonEmpty(records);

        Map<FlightSegment, WindCondition> map = new HashMap<>();

        for(FlightLeg leg : plan.legs())
        {
            for(FlightSegment segment : leg.segments())
            {
                double midLat = MidPoint(segment.startCoordinates().latitude(), segment.endCoordinates().latitude());
                double midLon = MidPoint(segment.startCoordinates().longitude(), segment.endCoordinates().longitude());

                WindRecord nearestRecord = null;
                double minDist = Double.MAX_VALUE;

                for(WindRecord record : records)
                {
                    double windMidLat = MidPoint(record.segment().startLat(), record.segment().endLat());
                    double windMidLon = MidPoint(record.segment().startLon(), record.segment().endLon());

                    double distance = Haversine(midLat, midLon, windMidLat, windMidLon);

                    if(distance < minDist)
                    {
                        minDist = distance;
                        nearestRecord = record;
                    }
                }

                if(nearestRecord != null)
                {
                    WindCondition condition = new WindCondition((int)nearestRecord.wind().directionDeg(), nearestRecord.wind().speedMs());
                    map.put(segment, condition);
                }
            }
        }

        return map;
    }

    public static double MidPoint(double a, double b)
    {
        return (a+b) / 2;
    }

    private static double Haversine(double lat1, double lon1, double lat2, double lon2) {

        final double EARTH_RADIUS_KM = 6371.0;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                        + Math.cos(Math.toRadians(lat1))
                        * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}
