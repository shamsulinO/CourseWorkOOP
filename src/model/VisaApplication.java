package model;
import java.time.LocalDate;
import java.util.UUID;

public abstract class VisaApplication {

    protected UUID applicationId;
    protected int applicantId;
    protected String visaType;
    protected LocalDate submissionDate;

    public VisaApplication(UUID applicationId,
                           int applicantId,
                           String visaType,
                           LocalDate submissionDate) {
        this.applicationId = applicationId;
        this.applicantId = applicantId;
        this.visaType = visaType;
        this.submissionDate = submissionDate;
    }

    public UUID getApplicationId() {
        return applicationId;
    }

    public int getApplicantId() {
        return applicantId;
    }

    public String getVisaType() {
        return visaType;
    }

    public LocalDate getSubmissionDate() {
        return submissionDate;
    }

    public abstract String getRequestType();

    public UUID setApplicationId(UUID elem) { return this.applicationId = elem; }
    public int setApplicantId(int elem) { return this.applicantId = elem; }
    public LocalDate setSubmissionDate(LocalDate elem) { return this.submissionDate = elem; }

}
