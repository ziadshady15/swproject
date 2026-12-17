package model;

public class Message {
    private String id;
    private String to;
    private String level;
    private String text;
    private String time;

    public Message(String id, String to, String level, String text, String time) {
        this.id = id;
        this.to = to;
        this.level = level;
        this.text = text;
        this.time = time;
    }

    public String getid() { return id; }
    public String getto() { return to; }
    public String getlevel() { return level; }
    public String gettext() { return text; }
    public String gettime() { return time; }

    public String toString() {
        return "[" + level + "] to " + to + ": " + text;
    }
}
