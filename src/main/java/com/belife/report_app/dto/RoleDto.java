package com.belife.report_app.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class RoleDto {

    private Long id;
    private String name;
    private String description;

    // Important pour l'affichage dans les CheckBox JavaFX
    @Override
    public String toString() {
        return name;
    }
}
