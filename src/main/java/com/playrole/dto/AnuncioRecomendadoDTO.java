package com.playrole.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Anuncio recomendado con score explicable: las razones siempre son señales
 * verificables del propio anuncio o del autor, nunca un ranking de personas.
 */
public class AnuncioRecomendadoDTO {

    private AnuncioDTO anuncio;
    private int score;
    private List<String> razones = new ArrayList<>();

    public AnuncioRecomendadoDTO() {
    }

    public AnuncioRecomendadoDTO(AnuncioDTO anuncio, int score, List<String> razones) {
        this.anuncio = anuncio;
        this.score = score;
        this.razones = razones != null ? razones : new ArrayList<>();
    }

    public AnuncioDTO getAnuncio() {
        return anuncio;
    }

    public void setAnuncio(AnuncioDTO anuncio) {
        this.anuncio = anuncio;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public List<String> getRazones() {
        return razones;
    }

    public void setRazones(List<String> razones) {
        this.razones = razones != null ? razones : new ArrayList<>();
    }
}
