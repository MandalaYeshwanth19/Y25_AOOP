package CaseStudy5_Hospital;

class VendorAdapter implements AlertPort,Infrastructure {
    public void send(String text){System.out.println(text);}
}
