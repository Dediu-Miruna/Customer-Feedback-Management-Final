package org.example.customerfeedback.services.audit;

import org.example.customerfeedback.domain.StatusIstoric;
import org.example.customerfeedback.domain.Ticket;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/**
 * Gestionează istoricul modificărilor.
 */
@Service
public class AuditServiceImpl implements AuditService {

    private static final DateTimeFormatter FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public List<StatusIstoric> getStatusHistory(Ticket ticket) {
        if (ticket == null || ticket.getIstorice() == null) {
            return List.of();
        }
        return ticket.getIstorice().stream()
                .sorted(Comparator.comparing(StatusIstoric::getModificatLa).reversed())
                .toList();
    }

    @Override
    public StatusIstoric getLastStatusChange(Ticket ticket) {
        return getStatusHistory(ticket).stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public int countStatusChanges(Ticket ticket) {
        if (ticket == null || ticket.getIstorice() == null) {
            return 0;
        }
        return ticket.getIstorice().size();
    }

    @Override
    public String generateAuditReport(Ticket ticket) {
        if (ticket == null) {
            return "Nu există date despre ticket";
        }

        StringBuilder report = new StringBuilder();
        report.append("═══════════════════════════════════════════════════════\n");
        report.append("           RAPORT AUDIT - TICKET #").append(ticket.getTicketId()).append("\n");
        report.append("═══════════════════════════════════════════════════════\n\n");
        
        report.append("📋 INFORMAȚII GENERALE\n");
        report.append("───────────────────────────────────────────────────────\n");
        report.append("  ID Ticket:      ").append(ticket.getTicketId()).append("\n");
        report.append("  Status curent:  ").append(ticket.getStatus().getDisplayName()).append("\n");
        report.append("  Prioritate:     ").append(ticket.getPrioritate().getDisplayName()).append("\n");
        report.append("  Creat la:       ").append(ticket.getCreatedAt().format(FORMATTER)).append("\n");
        
        if (ticket.getUpdatedAt() != null) {
            report.append("  Ultima modif.:  ").append(ticket.getUpdatedAt().format(FORMATTER)).append("\n");
        }
        
        if (ticket.getAtribuitLui() != null) {
            report.append("  Agent atribuit: ").append(ticket.getAtribuitLui().getNume()).append("\n");
        }
        
        if (ticket.getFeedback() != null) {
            report.append("  Feedback:       #").append(ticket.getFeedback().getFeedbackId())
                  .append(" - ").append(ticket.getFeedback().getTitlu()).append("\n");
        }
        
        report.append("\n📊 STATISTICI\n");
        report.append("───────────────────────────────────────────────────────\n");
        report.append("  Ore scurse:     ").append(ticket.getElapsedHours()).append(" ore\n");
        report.append("  SLA depășit:    ").append(ticket.isOverdue() ? "DA ⚠️" : "NU ✓").append("\n");
        report.append("  Progres SLA:    ").append(String.format("%.1f%%", ticket.getSlaProgressPercentage())).append("\n");
        report.append("  Nr. schimbări:  ").append(countStatusChanges(ticket)).append("\n");
        
        if (ticket.getResolutionTimeHours() != null) {
            report.append("  Timp rezolvare: ").append(ticket.getResolutionTimeHours()).append(" ore\n");
        }
        
        report.append("\n📜 ISTORIC STATUSURI\n");
        report.append("───────────────────────────────────────────────────────\n");
        
        List<StatusIstoric> history = getStatusHistory(ticket);
        if (history.isEmpty()) {
            report.append("  Nu există istoric de statusuri.\n");
        } else {
            for (StatusIstoric h : history) {
                report.append("  • ").append(h.getModificatLa().format(FORMATTER)).append("\n");
                report.append("    ").append(h.getVechiulStatus() != null ? h.getVechiulStatus() : "N/A")
                      .append(" → ").append(h.getNoulStatus()).append("\n");
                if (h.getModificatDe() != null) {
                    report.append("    De către: ").append(h.getModificatDe()).append("\n");
                }
                if (h.getMotiv() != null) {
                    report.append("    Motiv: ").append(h.getMotiv()).append("\n");
                }
                report.append("\n");
            }
        }
        
        report.append("═══════════════════════════════════════════════════════\n");
        report.append("Generat la: ").append(java.time.LocalDateTime.now().format(FORMATTER)).append("\n");
        
        return report.toString();
    }
}
