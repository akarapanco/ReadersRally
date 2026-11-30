
package com.scaledscholars.readersrally;

public class ReportedContent
{
    public String id;
    public String type;
    public String authorId;
    public String authorName;
    public String title;
    public String content;
    public String moderationStatus;

    public ReportedContent(String id, String type, String authorId, String authorName, String title, String content, String moderationStatus)
    {
        this.id = id;
        this.type = type;
        this.authorId = authorId;
        this.authorName = authorName;
        this.title = title;
        this.content = content;
        this.moderationStatus = moderationStatus;
    }

}
