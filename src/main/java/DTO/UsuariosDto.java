/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

import wsdl.Usuarios;

/**
 *
 * @author jhone
 */
public class UsuariosDto {
    
    private Integer idUser;
    private String nombres;
    private String apellidos;
    private String email;
    private String username;
    private String password;
    private Integer rolId;
    private String nombreRol;

    public UsuariosDto() {
    }

    
    public UsuariosDto(Usuarios user) {
        this.idUser = user.getIdUser();
        this.nombres = user.getNombres();
        this.apellidos = user.getApellidos();
        this.email = user.getEmail();
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.rolId = user.getRolId().getIdRol();
         this.nombreRol = user.getRolId().getNombreRol();
    }
    
    
    public UsuariosDto(Integer idUser, String nombres, String apellidos, String email, String username, String password, Integer rolId, String nombreRol) {
        this.idUser = idUser;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.email = email;
        this.username = username;
        this.password = password;
        this.rolId = rolId;
         this.nombreRol = nombreRol;
    }
    
    

    public Integer getIdUser() {
        return idUser;
    }

    public void setIdUser(Integer idUser) {
        this.idUser = idUser;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getRolId() {
        return rolId;
    }

    public void setRolId(Integer rolId) {
        this.rolId = rolId;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }
    
    
    
}
