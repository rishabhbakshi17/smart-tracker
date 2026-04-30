package tracker.service;

import tracker.model.Assignment;
import tracker.model.Assignment.Priority;
import tracker.model.Assignment.Status;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class AssignmentService {

    private final List<Assignment> assignments = new ArrayList<>();
    private final List<ReminderListener> listeners = new ArrayList<>();

    public interface ReminderListener {
        void onReminder(String message, Assignment assignment);
    }

    public void addListener(ReminderListener l) { listeners.add(l); }

    public void addAssignment(Assignment a) {
        assignments.add(a);
        checkAndNotify(a);
    }

    public void removeAssignment(int id) {
        assignments.removeIf(a -> a.getId() == id);
    }

    public List<Assignment> getAll() { return Collections.unmodifiableList(assignments); }

    public List<Assignment> getDueSoon(int days) {
        return assignments.stream()
            .filter(a -> a.getStatus() != Status.COMPLETED)
            .filter(a -> a.daysUntilDue() >= 0 && a.daysUntilDue() <= days)
            .sorted(Comparator.comparing(Assignment::getDueDate))
            .collect(Collectors.toList());
    }

    public List<Assignment> getOverdue() {
        return assignments.stream()
            .filter(Assignment::isOverdue)
            .collect(Collectors.toList());
    }

    public List<Assignment> getByStatus(Status s) {
        return assignments.stream().filter(a -> a.getStatus() == s).collect(Collectors.toList());
    }

    public List<Assignment> getByPriority(Priority p) {
        return assignments.stream().filter(a -> a.getPriority() == p).collect(Collectors.toList());
    }

    public Map<String, Long> getStatsBySubject() {
        return assignments.stream().collect(Collectors.groupingBy(Assignment::getSubject, Collectors.counting()));
    }

    public Map<Status, Long> getStatsByStatus() {
        return assignments.stream().collect(Collectors.groupingBy(Assignment::getStatus, Collectors.counting()));
    }

    public void checkAllReminders() {
        assignments.forEach(this::checkAndNotify);
    }

    private void checkAndNotify(Assignment a) {
        if (a.getStatus() == Status.COMPLETED) return;
        long days = a.daysUntilDue();
        String msg = null;
        if (days < 0)  msg = "⚠️ OVERDUE: \"" + a.getTitle() + "\" was due " + Math.abs(days) + " day(s) ago!";
        else if (days == 0) msg = "🔔 DUE TODAY: \"" + a.getTitle() + "\" is due today!";
        else if (days == 1) msg = "⏰ TOMORROW: \"" + a.getTitle() + "\" is due tomorrow!";
        else if (days <= 3) msg = "📅 SOON: \"" + a.getTitle() + "\" is due in " + days + " days.";
        if (msg != null) { String fm = msg; listeners.forEach(l -> l.onReminder(fm, a)); }
    }

    public void updateStatus(int id, Status status) {
        assignments.stream().filter(a -> a.getId() == id).findFirst().ifPresent(a -> {
            a.setStatus(status);
            if (status == Status.COMPLETED) a.setProgress(100);
        });
    }

    public void updateProgress(int id, int progress) {
        assignments.stream().filter(a -> a.getId() == id).findFirst().ifPresent(a -> {
            a.setProgress(progress);
            if (progress == 100) a.setStatus(Status.COMPLETED);
            else if (progress > 0 && a.getStatus() == Status.PENDING) a.setStatus(Status.IN_PROGRESS);
        });
    }

    public Optional<Assignment> findById(int id) {
        return assignments.stream().filter(a -> a.getId() == id).findFirst();
    }

    // ── demo data ────────────────────────────────────────────────────────────

    public void loadSampleData() {
        addAssignment(new Assignment("Math Calculus Assignment", "Mathematics",
            "Solve integration problems from chapter 5", LocalDate.now().plusDays(2), Priority.HIGH));
        addAssignment(new Assignment("Physics Lab Report", "Physics",
            "Write report on pendulum experiment", LocalDate.now().plusDays(5), Priority.MEDIUM));
        addAssignment(new Assignment("Java Project", "Computer Science",
            "Build a GUI application", LocalDate.now().plusDays(1), Priority.URGENT));
        addAssignment(new Assignment("History Essay", "History",
            "2000-word essay on World War II causes", LocalDate.now().plusDays(7), Priority.MEDIUM));
        addAssignment(new Assignment("Chemistry Worksheet", "Chemistry",
            "Complete periodic table exercises", LocalDate.now().minusDays(1), Priority.HIGH));
        Assignment done = new Assignment("English Literature", "English",
            "Read chapters 10-15 of the novel", LocalDate.now().minusDays(3), Priority.LOW);
        done.setStatus(Status.COMPLETED); done.setProgress(100);
        assignments.add(done);
    }
}
