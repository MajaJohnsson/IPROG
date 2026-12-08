
public class RESTClient {

    //väderprognoser (Open-Meteo / SMHI)
    
    public static void main(String[] args) {
        
    }

    public String getUserSearchWord () {
        String text = "test";
        String test = URLEncoder.encode(text, StandardCharsets.UTF_8);
        return test;
    }

    //hämta data från öppen webbtjänst
    //låta användaren påverka vad som hämtas (ex ort, datum, sökord)
    //hämta i HttpClient och göra om svaret i JSOn till egna klasser
    public void getData () {

    }

    //visa data från webbtjänst
    //visa resultatet på ett begripligt sätt (ex tabell elle lista)
    //kontrollera statuskod
    //begripligt meddelande om:
    // - servern inte svarar
    // - servern svarar med fel
    // - svaret inte går att tolka

    public void changeResponseToGson (String response) {

    }

}