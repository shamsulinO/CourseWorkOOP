package model;

import java.time.LocalDate;
import java.util.UUID;

public class TouristVisa extends VisaApplication {

    private String visaType;
    private String travelDates;
    private String destinationCountry;

    public TouristVisa(UUID applicationId,
                       int applicantId,
                       String visaType,
                       LocalDate submissionDate,
                       String travelD,
                       String destinationC) {

        super(applicationId, applicantId, visaType, submissionDate);
        
        this.visaType = visaType;
        this.travelDates = travelD;
        this.destinationCountry = destinationC;
    }

    @Override
    public String getRequestType() {
        return visaType;
    }

    public String getTravelDates() {
        return this.travelDates;
    }

    public String getDestinationCountry() {
        return this.destinationCountry;
    }

    public void setUniversity(String university) {
        this.travelDates = university;
    }

    public void setProgramName(String programName) {
        this.destinationCountry = programName;
    }
}
