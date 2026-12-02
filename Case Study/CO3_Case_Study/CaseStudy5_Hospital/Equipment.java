package CaseStudy5_Hospital;

class Equipment {
    boolean available=true;
    void maintenance(){
        if(!available) throw new IllegalStateException();
        available=false;
    }
}
