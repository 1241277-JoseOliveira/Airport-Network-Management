package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanStatus;
import eapli.exemplo.flightplanmanagement.domain.FlightSegment;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.flightplanmanagement.domain.WindCondition;
import eapli.exemplo.weathermanagement.domain.WindRecord;
import eapli.exemplo.weathermanagement.repositories.WindRecordRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.validations.Preconditions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

@UseCaseController
public class InsertFlightWeatherDataController {

    FlightPlanRepository flightPlanRepository = PersistenceContext.repositories().flightPlans();
    WindRecordRepository windRecordRepository = PersistenceContext.repositories().windRecords();
    WeatherMatchingService weatherMatchingService = new WeatherMatchingService();

    public List<FlightPlan> ListFlightPlans()
    {
        List<FlightPlan> plans = new ArrayList<>();
        Iterable<FlightPlan> allPlans = flightPlanRepository.findAll();

        for(FlightPlan p : allPlans)
        {
            if(p.status() == FlightPlanStatus.DRAFT || p.status() == FlightPlanStatus.VALIDATED)
                plans.add(p);
        }

        return plans;
    }

    public String ApplyWeatherToFlightPlan(FlightPlan plan)
    {
        Preconditions.nonNull(plan);

        AreaCode areaCode = plan.legs().getFirst().departure().fullAirport().areaCode();
        LocalDateTime dateTime = plan.legs().getFirst().departure().dateTime();

        Iterable<WindRecord> records = windRecordRepository.findByAcaCodeAndDate(areaCode.code(), LocalDate.from(dateTime));

        if(!records.iterator().hasNext())
            return "No available wind records corresponding to given plan!";

        List<WindRecord> recordList = new ArrayList<>();
        records.forEach(recordList::add);

        Map<FlightSegment, WindCondition> map = weatherMatchingService.match(plan, recordList);
        plan.applyWeatherData(map);
        flightPlanRepository.save(plan);

        return "Flight Plan set to DRAFT\n" +
                "Updated " + map.size() + " flight segments!";
    }
}
