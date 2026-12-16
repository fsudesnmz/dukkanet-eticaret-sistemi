package com.klu.ecommerce.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReviewRequest {

    @Min(value = 1, message = "Puan en az 1 olmalıdır.")
    @Max(value = 5, message = "Puan en fazla 5 olmalıdır.")
    private int rating = 5;

    @NotBlank(message = "Yorum metni boş olamaz.")
    @Size(min = 5, max = 500, message = "Yorumunuz 5 ile 500 karakter arasında olmalıdır.")
    private String comment;

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
