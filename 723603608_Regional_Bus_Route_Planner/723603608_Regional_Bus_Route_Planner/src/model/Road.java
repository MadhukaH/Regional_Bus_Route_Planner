package model;

public record Road(int roadId, int stopA, int stopB, String routeNo,
                   int originalMinutes, int timeMinutes, int fareRs) {}
