package au.edu.melbournepolytechnic.wiki.service;

public class InvalidEntry extends RuntimeException {
    public InvalidEntry(String explanation) {
        super(explanation);
    }
}
