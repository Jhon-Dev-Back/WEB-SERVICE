/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSF/JSFManagedBean.java to edit this template
 */
package controller;

import javax.inject.Named;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import wsdl.Registro;
import wsdl.Registro_Service;
import wsdl.Usuarios;

/**
 *
 * @author jhone
 */
@Named(value = "registroController")
@ViewScoped
public class registroController implements Serializable {

    private Usuarios users = new Usuarios();

    public registroController() {
    }

    public Usuarios getUsers() {
        return users;
    }

    public void setUsers(Usuarios users) {
        this.users = users;
    }

    public String crearUsuarios() {

        if (!this.users.getEmail().isEmpty() && !this.users.getNombres().isEmpty()
                && !this.users.getApellidos().isEmpty() && !this.users.getUsername().isEmpty()
                && !this.users.getPassword().isEmpty()) {

            if (this.users.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$") && !this.users.getEmail().contains(" ")) {

                if (this.users.getUsername().matches("^[a-zA-Z0-9.#_$]+$") && !this.users.getUsername().contains(" ")) {
                    if (this.users.getPassword().matches("^[a-zA-Z0-9.#_$]+$") && !this.users.getPassword().contains(" ")) {

                        try {
                            Usuarios us = new Usuarios();
                            us.setApellidos(this.users.getApellidos().trim());
                            us.setNombres(this.users.getNombres().trim());
                            us.setEmail(this.users.getEmail().trim());
                            us.setUsername(this.users.getUsername().trim());
                            us.setPassword(this.users.getPassword().trim());

                            Registro_Service service = new Registro_Service();

                            Registro por = service.getRegistroPort();

                            String response = por.registro(us);
                            if (response.equals("creado")) {
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Usuario Creado Exitosamente", null));
                                return null;
                            } else if (response.equals("existec")) {
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ya existe un usuario con este correo", null));
                                return null;
                            } else if (response.equals("existeu")) {
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ya existe un usuario con este nombre de usuario", null));
                                return null;
                            } else {
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", null));
                            }
                        } catch (Exception e) {
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error en el registro", null));
                        }
                    } else {
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_ERROR, "No se permite la contraseña con espacios y solo puedes usar letras, numeros y los simbolos: #_$.", null));
                        return null;
                    }
                } else {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, "No se permite el nombre de usuario con espacios y solo puedes usar letras, numeros y los simbolos: #_$.", null));
                    return null;
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ingrese un correo valido por favor", null));
                return null;
            }

        }
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Llene todos los campos, por favor", null));
        return null;

    }

}
