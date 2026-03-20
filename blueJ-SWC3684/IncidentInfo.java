
/**
 * Write a description of class IncidentInfo here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class IncidentInfo {
    private String incidentId;
    private String incidentType;
    private int severityLevel;
    private String reportDate;
    private String estimatedResolutionTime;
    private double impactCost;

    public IncidentInfo(String id, String type, int severity, String date, String time, double cost) {
        this.incidentId = id;
        this.incidentType = type;
        this.severityLevel = severity;
        this.reportDate = date;
        this.estimatedResolutionTime = time;
        this.impactCost = cost;
    }

    // --- GETTERS ---
    public String getIncidentId() { 
        return incidentId; 
    }

    public String getIncidentType() { 
        return incidentType; 
    }

    public int getSeverityLevel()  { 
        return severityLevel;
    }

    public String getReportDate()  { 
        return reportDate; 
    }

    public String getEstimatedResolutionTime() { 
        return estimatedResolutionTime; 
    }

    public double getImpactCost() { 
        return impactCost; 
    }
}
 