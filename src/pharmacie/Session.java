package pharmacie;
public final class Session {
    private Session(){}
    private static int userId;
    private static String login="";
    private static String role="";
    public static int id(){return userId;}
    public static String login(){return login;}
    public static String role(){return role;}
    public static void start(int id,String name,String userRole){userId=id;login=name;role=userRole;}
    public static void clear(){userId=0;login="";role="";}
}
