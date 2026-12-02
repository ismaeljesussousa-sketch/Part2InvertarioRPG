package modelo;

public class Arma extends Item {
    private int dano;

    public Arma(int id, String nome, double peso, int valor, int dano) {
        super(id, nome, peso, valor);
        this.dano = dano;
    }

    public int getDano() { return dano; }
    public void setDano(int dano) { this.dano = dano; }

    @Override
    public String getTipo() { return "Arma"; }

    @Override
    public String getEfeito() { return "Dano: " + dano; }
}