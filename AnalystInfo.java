
/**
 * Write a description of class AnalystInfo here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
import java.util.LinkedList;
import java.util.List;

public class AnalystInfo {
    private String analystId;
    private String analystName;
    private String expertiseArea;
    private List<IncidentInfo> incidents; // Phase 1: LinkedList requirement

    public AnalystInfo(String id, String name, String expertise) {
        this.analystId = id;
        this.analystName = name;
        this.expertiseArea = expertise;
        this.incidents = new LinkedList<>();
    }

    // --- STANDARD GETTERS ---
    public String getAnalystId() { 
        return analystId; 
    }

    public String getAnalystName() { 
        return analystName; 
    }

    public String getExpertiseArea() {
        return expertiseArea;
    }

    public List<IncidentInfo> getIncidents() { 
        return incidents; 
    }

    // --- LOGIC GETTERS FOR PHASES 2 & 3 ---
    public int getIncidentCount() {
        return incidents.size();
    }

    public double getTotalImpactCost() {
        double total = 0;
        for (IncidentInfo inc : incidents) {
            total += inc.getImpactCost();
        }
        return total;
    }

    public void addIncident(IncidentInfo incident) {
        this.incidents.add(incident);
    }
}
 