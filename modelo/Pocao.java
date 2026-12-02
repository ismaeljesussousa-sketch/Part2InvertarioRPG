package modelo;

public class Pocao extends Item {
    private int cura;

    public Pocao(int id, String nome, double peso, int valor, int cura) {
        super(id, nome, peso, valor);
        this.cura = cura;
    }

    public int getCura() { return cura; }
    public void setCura(int cura) { this.cura = cura; }

    @Override
    public String getTipo() { return "Pocao"; }

    @Override
    public String getEfeito() { return "Cura: " + cura + " HP"; }
}