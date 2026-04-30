package tracker.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Assignment {

    public enum Priority { LOW, MEDIUM, HIGH, URGENT }
    public enum Status   { PENDING, IN_PROGRESS, COMPLETED, OVERDUE }

    private static int counter = 1;

    private int id;
    private String title, subject, description, notes;
    private LocalDate dueDate;
    private Priority priority;
    private Status status;
    private int progress;
    private LocalDateTime createdAt;

    public Assignment(String title, String subject, String description,
                      LocalDate dueDate, Priority priority) {
        this.id = counter++;
        this.title = title; this.subject = subject;
        this.description = description; this.dueDate = dueDate;
        this.priority = priority; this.status = Status.PENDING;
        this.progress = 0; this.createdAt = LocalDateTime.now(); this.notes = "";
    }

    public long daysUntilDue()    { return ChronoUnit.DAYS.between(LocalDate.now(), dueDate); }
    public boolean isOverdue()    { return LocalDate.now().isAfter(dueDate) && status != Status.COMPLETED; }
    public String getDueDateFormatted() { return dueDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")); }
    public String getUrgencyLabel() {
        if (status == Status.COMPLETED) return "Done";
        long d = daysUntilDue();
        if (d < 0)  return "Overdue " + Math.abs(d) + "d";
        if (d == 0) return "Due Today!";
        if (d == 1) return "Due Tomorrow";
        return "Due in " + d + "d";
    }

    public int getId()                  { return id; }
    public String getTitle()            { return title; }
    public void setTitle(String v)      { title = v; }
    public String getSubject()          { return subject; }
    public void setSubject(String v)    { subject = v; }
    public String getDescription()      { return description; }
    public void setDescription(String v){ description = v; }
    public LocalDate getDueDate()       { return dueDate; }
    public void setDueDate(LocalDate v) { dueDate = v; }
    public Priority getPriority()       { return priority; }
    public void setPriority(Priority v) { priority = v; }
    public Status getStatus()           { return status; }
    public void setStatus(Status v)     { status = v; }
    public int getProgress()            { return progress; }
    public void setProgress(int v)      { progress = Math.max(0,Math.min(100,v)); }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getNotes()            { return notes; }
    public void setNotes(String v)      { notes = v; }
}
