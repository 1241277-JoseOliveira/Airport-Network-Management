package Repositories;

public class Repositories {
    public static Repositories instance;
    private AirControlAreaRepository airControlAreaRepository;

    public static Repositories getInstance() {
        if (instance == null) {
            synchronized (Repositories.class) {
                instance = new Repositories();
            }
        }
        return instance;
    }

    public Repositories()
    {
        airControlAreaRepository = new AirControlAreaRepository();
    }

    public AirControlAreaRepository getAirControlAreaRepository() {return airControlAreaRepository;}
}
