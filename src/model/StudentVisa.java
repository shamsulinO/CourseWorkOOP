package model;

import java.time.LocalDate;
import java.util.UUID;

public class StudentVisa extends VisaApplication {

    private String visaType;
    private String university;
    private String programName;

    public StudentVisa(UUID applicationId,
                       int applicantId,
                       String visaType,
                       LocalDate submissionDate,
                       String university,
                       String programName) {

        super(applicationId, applicantId, visaType, submissionDate);
        
        this.visaType = visaType;
        this.university = university;
        this.programName = programName;
    }

    @Override
    public String getRequestType() {
        return visaType;
    }

    public String getUniversity() {
        return university;
    }

    public String getProgramName() {
        return programName;
    }

    public void setUniversity(String university) {
        this.university = university;
    }

    public void setProgramName(String programName) {
        this.programName = programName;
    }
}
