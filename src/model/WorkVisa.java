package model;

import java.time.LocalDate;
import java.util.UUID;

public class WorkVisa extends VisaApplication {

    private String visaType;
    private String employer;
    private String contractDuration;

    public WorkVisa(UUID applicationId,
                       int applicantId,
                       String visaType,
                       LocalDate submissionDate,
                       String u,
                       String p) {

        super(applicationId, applicantId, visaType, submissionDate);
        
        this.visaType = visaType;
        this.employer = u;
        this.contractDuration = p;
    }

    @Override
    public String getRequestType() {
        return this.visaType;
    }

    public String getEmployer() {
        return this.employer;
    }

    public String getContractDuration() {
        return this.contractDuration;
    }

    public void setUniversity(String university) {
        this.employer = university;
    }

    public void setProgramName(String programName) {
        this.contractDuration = programName;
    }
}
