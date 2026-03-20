
/**
 * Write a description of class z here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
import java.util.*;
import java.io.*;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;
import java.util.List;
public class SOCManagement {

    public static void main(String[] args) {

        // ═══════════════════════════════════════════════════════
        // PHASE 1: DATA STORAGE — LinkedList
        // ═══════════════════════════════════════════════════════
        LinkedList<AnalystInfo> analystList = new LinkedList<>();

        // Phase 2 Queues
        Queue<AnalystInfo> internalQ = new LinkedList<AnalystInfo>();
        Queue<AnalystInfo> externalQ = new LinkedList<AnalystInfo>();
        Queue<AnalystInfo> criticalQ = new LinkedList<AnalystInfo>();

        // Phase 3 Stack
        Stack<AnalystInfo> resolvedStack = new Stack<AnalystInfo>();

        // --- READ FILE ---
        // SOC.txt 
        // AnalystID, AnalystName, ExpertiseArea, IncidentID, Type, Severity, Date, Time, Cost
        try {
            BufferedReader in = new BufferedReader(new FileReader("SOC.txt"));
            String inData;

            while ((inData = in.readLine()) != null) {
                inData = inData.trim();
                if (inData.isEmpty()) continue; // skip blank lines

                StringTokenizer st = new StringTokenizer(inData, ",");

                String aId    = st.nextToken().trim();
                String aName  = st.nextToken().trim();
                String aExp   = st.nextToken().trim();
                String iId    = st.nextToken().trim();
                String iType  = st.nextToken().trim();
                int    iSev   = Integer.parseInt(st.nextToken().trim());
                String iDate  = st.nextToken().trim();
                String iTime  = st.nextToken().trim();
                double iCost  = Double.parseDouble(st.nextToken().trim());

                // Create Incident object
                IncidentInfo newIncident = new IncidentInfo(iId, iType, iSev, iDate, iTime, iCost);

                // Search LinkedList for existing analyst
                AnalystInfo currentAnalyst = null;
                for (AnalystInfo a : analystList) {
                    if (a.getAnalystId().equals(aId)) {
                        currentAnalyst = a;
                        break;
                    }
                }

                // If analyst not found, create and add to LinkedList
                if (currentAnalyst == null) {
                    currentAnalyst = new AnalystInfo(aId, aName, aExp);
                    analystList.add(currentAnalyst);
                }

                // Link incident to analyst (Has-A relationship)
                currentAnalyst.addIncident(newIncident);
            }
            in.close();

        } catch (FileNotFoundException e) {
            System.out.println("ERROR: SOC.txt not found. Place it in the same folder.");
            return;
        } catch (IOException e) {
            System.out.println("ERROR reading file: " + e.getMessage());
            return;
        }

        // --- DISPLAY PHASE 1 RESULTS ---
        System.out.println("=".repeat(65));
        System.out.println("  PHASE 1 - DATA MODELING (LinkedList)");
        System.out.println("=".repeat(65));
        System.out.printf("  Loaded %d analysts from SOC.txt%n%n", analystList.size());
        System.out.printf("  %-6s | %-18s | %-22s | %-9s | %s%n",
            "ID", "Name", "Expertise", "Incidents", "Total Cost (RM)");
        System.out.println("  " + "-".repeat(80));
        for (AnalystInfo a : analystList) {
            System.out.printf("  %-6s | %-18s | %-22s | %-9d | %.2f%n",
                a.getAnalystId(), a.getAnalystName(), a.getExpertiseArea(),
                a.getIncidentCount(), a.getTotalImpactCost());
        }
        System.out.println("  " + "-".repeat(80));

        // ═══════════════════════════════════════════════════════
        // PHASE 2: INCIDENT ROUTING — Queues
        //   <= 3 incidents → alternate Q1 (Internal) / Q2 (External)
        //   >  3 incidents → Q3 (Critical)
        // ═══════════════════════════════════════════════════════
        int toggle = 0;
        for (AnalystInfo a : analystList) {
            if (a.getIncidentCount() > 3) {
                criticalQ.add(a);
            } else {
                if (toggle % 2 == 0) {
                    internalQ.add(a);
                } else {
                    externalQ.add(a);
                }
                toggle++;
            }
        }

        // --- DISPLAY PHASE 2 RESULTS ---
        System.out.println("\n" + "=".repeat(65));
        System.out.println("  PHASE 2 - INCIDENT ROUTING (Queue)");
        System.out.println("=".repeat(65));
        System.out.printf("  Q1 Internal Queue : %d analysts%n", internalQ.size());
        System.out.printf("  Q2 External Queue : %d analysts%n", externalQ.size());
        System.out.printf("  Q3 Critical Queue : %d analysts%n%n", criticalQ.size());

        displayQueue("Q1 - INTERNAL THREAT QUEUE", internalQ);
        displayQueue("Q2 - EXTERNAL THREAT QUEUE", externalQ);
        displayQueue("Q3 - CRITICAL INCIDENT QUEUE", criticalQ);

        // ═══════════════════════════════════════════════════════
        // PHASE 3: RESOLUTION — Stack
        //   Process batches of 5: Internal → External → Critical → repeat
        // ═══════════════════════════════════════════════════════
        System.out.println("\n" + "=".repeat(65));
        System.out.println("  PHASE 3 - INCIDENT RESOLUTION (Stack)");
        System.out.println("=".repeat(65));

        int round = 1;
        while (!internalQ.isEmpty() || !externalQ.isEmpty() || !criticalQ.isEmpty()) {
            System.out.println("\n  -- Round " + round++ + " --");
            processBatch(internalQ, resolvedStack, "Internal");
            processBatch(externalQ, resolvedStack, "External");
            processBatch(criticalQ, resolvedStack, "Critical");
        }

        // --- DISPLAY FINAL RESOLUTION REPORT (LIFO) ---
        System.out.println("\n" + "=".repeat(65));
        System.out.println("  FINAL RESOLUTION REPORT (Stack - LIFO Order)");
        System.out.println("=".repeat(65));

        if (resolvedStack.isEmpty()) {
            System.out.println("  No data in stack.");
        } else {
            double grandTotal = 0;
            // Pop all from stack (LIFO - last in, first out)
            while (!resolvedStack.isEmpty()) {
                AnalystInfo res = resolvedStack.pop();
                System.out.printf("%n  Analyst     : %s (%s)%n",
                    res.getAnalystName(), res.getAnalystId());
                System.out.printf("  Expertise   : %s%n", res.getExpertiseArea());
                System.out.printf("  Incidents   : %d%n", res.getIncidentCount());
                // Show each incident
                for (IncidentInfo inc : res.getIncidents()) {
                    System.out.printf("    > %-6s %-22s Sev:%-2d Date:%-12s ERT:%-5s RM %.2f%n",
                        inc.getIncidentId(), inc.getIncidentType(),
                        inc.getSeverityLevel(), inc.getReportDate(),
                        inc.getEstimatedResolutionTime(), inc.getImpactCost());
                }
                System.out.printf("  Total Cost  : RM %.2f%n", res.getTotalImpactCost());
                grandTotal += res.getTotalImpactCost();
            }
            System.out.println("\n" + "=".repeat(65));
            System.out.printf("  GRAND TOTAL RESOLVED : RM %.2f%n", grandTotal);
            System.out.println("=".repeat(65));
        }
    }

    // ── Dequeue up to 5 analysts → push to resolvedStack ────
    public static void processBatch(Queue<AnalystInfo> q,
    Stack<AnalystInfo> s,
    String queueName) {
        if (q.isEmpty()) return;
        int count = 0;
        System.out.printf("  [%s Queue] processing:%n", queueName);
        while (!q.isEmpty() && count < 5) {
            AnalystInfo analyst = q.poll();      // FIFO — take from front
            s.push(analyst);                     // LIFO — push onto stack
            System.out.printf("    Resolved: %-18s | %d incident(s) | RM %.2f%n",
                analyst.getAnalystName(),
                analyst.getIncidentCount(),
                analyst.getTotalImpactCost());
            count++;
        }
        System.out.printf("    Remaining in queue: %d%n", q.size());
    }

    // ── Display queue contents without removing ──────────────
    public static void displayQueue(String label, Queue<AnalystInfo> queue) {
        System.out.println("\n  " + label);
        System.out.println("  " + "-".repeat(60));
        if (queue.isEmpty()) { System.out.println("  (empty)"); return; }
        double total = 0;
        for (AnalystInfo a : queue) {
            System.out.printf("  > %-18s | %-22s | %d incident(s) | RM %.2f%n",
                a.getAnalystName(), a.getExpertiseArea(),
                a.getIncidentCount(), a.getTotalImpactCost());
            total += a.getTotalImpactCost();
        }
        System.out.printf("  Queue Total Impact Cost: RM %.2f%n", total);
    }
}

