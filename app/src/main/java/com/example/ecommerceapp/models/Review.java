package com.example.ecommerceapp.models;

import java.io.Serializable;

public class Review implements Serializable {
    private String author;
    private double rating;
    private String comment;
    private String tag;
    private String date;

    public Review() {}

    public Review(String author, double rating, String comment, String tag, String date) {
        this.author = author;
        this.rating = rating;
        this.comment = comment;
        this.tag = tag;
        this.date = date;
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
