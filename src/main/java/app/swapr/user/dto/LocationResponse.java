package app.swapr.user.dto;

import app.swapr.user.model.City;

/** The centre point of the city a user has chosen. */
public record LocationResponse(double latitude, double longitude) {

  /** Returns the location of the city, or null when there is no city. */
  public static LocationResponse from(City city) {
    return city == null ? null : new LocationResponse(city.latitude(), city.longitude());
  }
}
