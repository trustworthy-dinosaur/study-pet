package mascota;

import java.time.LocalDate;

import javax.swing.ImageIcon;

public class Mascota {
	ImageIcon imagen = new ImageIcon("images/mascota.png");
	int estomago = 10;
	int felicidad = 40;
	int energia = 90;
	LocalDate cumple = LocalDate.of(2026, 12, 2);
	
	public LocalDate getCumple() {
		return cumple;
	}

	public void setCumple(LocalDate cumple) {
		this.cumple = cumple;
	}

	public ImageIcon getImagen() {
		return imagen;
	}

	public int getEstomago() {
		return estomago;
	}

	public void setEstomago(int estomago) {
		this.estomago = estomago;
	}

	public int getFelicidad() {
		return felicidad;
	}

	public void setFelicidad(int felicidad) {
		this.felicidad = felicidad;
	}

	public int getEnergia() {
		return energia;
	}

	public void setEnergia(int energia) {
		this.energia = energia;
	}

	public void setImagen(ImageIcon imagen) {
		this.imagen = imagen;
	}
	
}
