package com.ecodriverapp.request;


import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

@Root(name = "Signature_upload", strict = false)
public class CustomerSignature {
    @Element(name = "BookingNumber", required = false)
    String BookingNumber;

    @Element(name = "Token", required = false)
    String Token;

    @Element(name = "image", required = false)
    String image;

    @Element(name = "rating", required = false)
    String rating;

    public String getBookingNumber() {
        return BookingNumber;
    }

    public CustomerSignature setBookingNumber(String bookingNumber) {
        BookingNumber = bookingNumber;
        return this;
    }

    public String getToken() {
        return Token;
    }

    public CustomerSignature setToken(String token) {
        Token = token;
        return this;
    }

    public String getImage() {
        return image;
    }

    public CustomerSignature setImage(String image) {
        this.image = image;
        return this;
    }

    public String getRating() {
        return rating;
    }

    public CustomerSignature setRating(String rating) {
        this.rating = rating;
        return this;
    }
}
