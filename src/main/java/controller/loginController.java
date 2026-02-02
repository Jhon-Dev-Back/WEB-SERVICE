/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSF/JSFManagedBean.java to edit this template
 */
package controller;

import DTO.UsuariosDto;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import javax.inject.Named;
import javax.enterprise.context.SessionScoped;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;

import wsdl.Login;
import wsdl.Login_Service;
import wsdl.Usuarios;

/**
 *
 * @author jhone
 */
@Named(value = "loginController")
@SessionScoped
public class loginController implements Serializable {

    private Usuarios user = new Usuarios();
    private UsuariosDto userdto = new UsuariosDto();

    public loginController(String contrasenna, String username) {
        this.contrasenna = contrasenna;
        this.username = username;
    }

    private String contrasenna;
    private String username;

    public String getContrasenna() {
        return contrasenna;
    }

    public void setContrasenna(String contrasenna) {
        this.contrasenna = contrasenna;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // ------------------------------------------------------------ VARIABLES PARA CAMBIAR PASSWORD 
    private String contra_new;
    private String contra_confirm;

    public String getContra_new() {
        return contra_new;
    }

    public void setContra_new(String contra_new) {
        this.contra_new = contra_new;
    }

    public String getContra_confirm() {
        return contra_confirm;
    }

    public void setContra_confirm(String contra_confirm) {
        this.contra_confirm = contra_confirm;
    }

    //----------------------------------------------------------------------------------   
    private String responseLog;

    public String getResponseLog() {
        return responseLog;
    }

    public void setResponseLog(String responseLog) {
        this.responseLog = responseLog;
    }

    public Usuarios getUser() {
        return user;
    }

    public void setUser(Usuarios user) {
        this.user = user;
    }

    public UsuariosDto getUserdto() {
        return userdto;
    }

    public void setUserdto(UsuariosDto userdto) {
        this.userdto = userdto;
    }

    public loginController() {

    }

    public String initSesion() {

        this.user.setUsername(username);
        this.user.setPassword(contrasenna);
        if (!this.user.getUsername().isEmpty() && !this.user.getPassword().isEmpty()) {
            try {
                Login_Service conex = new Login_Service();

                Login port = conex.getLoginPort();

                this.user = port.sesion(this.user.getUsername(), this.user.getPassword());

                if (this.user != null && this.user.getRolId().getIdRol() == 1) {
                    HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(true);
                    sesion.setAttribute("usuario", user);
                    return "views/inicioAdmin.xhtml?faces-redirect=true";

                } else if (this.user != null && this.user.getRolId().getIdRol() == 2) {
                    HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(true);
                    sesion.setAttribute("usuario", user);
                    return "views/initTemplate.xhtml?faces-redirect=true";
                } else {
                    this.user = new Usuarios();
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Usuario y/o contraseña incorrectas", null));
                    return null;
                }
            } catch (Exception e) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al comunicarse con el Web Service", null));
                return "Error Durante la conexion al Soap";
            }

        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Por favor Llene todos los campos", null));
            this.user = new Usuarios();
            return null;
        }

    }

    public Usuarios cambiarPass() {
        try {
            Login_Service conex = new Login_Service();

            Login port = conex.getLoginPort();
            if (!this.contra_confirm.isEmpty() && !this.contra_new.isEmpty() && !this.user.getPassword().isEmpty()) {
                if (this.contra_new.matches("^[a-zA-Z0-9.#_$]+$") && !this.contra_new.contains(" ")
                        && this.contra_confirm.matches("^[a-zA-Z0-9.#_$]+$") && !this.contra_confirm.contains(" ")) {
                    if (this.contra_new.equals(this.contra_confirm)) {
                        Usuarios usp = port.password(this.contra_new, this.user);
                        if (usp != null) {
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Contraseña Cambiada exitosamnete", null));
                            return usp;
                        } else {
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Contraseña incorrecta", null));
                            return null;
                        }
                    } else {
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_ERROR, "La contraseña nueva no coincide", null));
                        return null;
                    }
                } else {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, "No se permiten espacions en blanco, solo letras, numeros y los simbolos: # _ . $.", null));
                    return null;
                }

            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Por favor llene todos los campos", null));
                return null;
            }

        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al servicio web", null));
            return null;
        }
    }

    public String editUsers() {
        if (!this.user.getEmail().isEmpty() && !this.user.getNombres().isEmpty()
                && !this.user.getApellidos().isEmpty() && !this.user.getUsername().isEmpty()) {

            if (this.user.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$") && !this.user.getEmail().contains(" ")) {

                if (this.user.getUsername().matches("^[a-zA-Z0-9.#_$]+$") && !this.user.getUsername().contains(" ")) {

                    try {
                        FacesContext context = FacesContext.getCurrentInstance();
                        Usuarios user_sesion = (Usuarios) context.getExternalContext().getSessionMap().get("usuario");
                        Usuarios us = new Usuarios();
                        us.setIdUser(user_sesion.getIdUser());
                        us.setApellidos(this.user.getApellidos().trim());
                        us.setNombres(this.user.getNombres().trim());
                        us.setEmail(this.user.getEmail().trim());
                        us.setUsername(this.user.getUsername().trim());

                        Login_Service service = new Login_Service();

                        Login por = service.getLoginPort();

                        String response = por.editU(us);
                        if (response.equals("editado")) {
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Usuario Editado Exitosamente", "MSG_INFO"));
                            return null;
                        } else if (response.equals("correo")) {
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ya existe un usuario con este correo", null));
                            return null;
                        } else if (response.equals("usuario")) {
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ya existe un usuario con este nombre de usuario", null));
                            return null;
                        } else {
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", null));
                        }
                    } catch (Exception e) {
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error en la edicion", null));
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

    public List<UsuariosDto> allUser() {
        try {
            HttpURLConnection connection = null;

            String url_rest = "http://localhost:8084/dto";
            URL url = new URL(url_rest);

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            int status = connection.getResponseCode();

            InputStream inputStream;
            if (status >= 200 && status < 300) {
                inputStream = connection.getInputStream();
            } else {
                inputStream = connection.getErrorStream();
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream)
            );

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

            ObjectMapper mapper = new ObjectMapper();

            String json = response.toString().trim();

            List<UsuariosDto> usuarios = mapper.readValue(
                    json,
                    new TypeReference<List<UsuariosDto>>() {
            }
            );

            return usuarios;

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    public void editarUsuarioUno(UsuariosDto user) {
        this.userdto = user;

    }

    public String cancelar() {
        this.userdto = new UsuariosDto();
        return "views/inicioAdmin.xhtml?faces-redirect=true";
    }

    public String eliminarUsuario(UsuariosDto user) throws UnsupportedEncodingException, IOException {
        try {
            HttpURLConnection connection = null;

            String url_rest = "http://localhost:8084/delete";
            URL url = new URL(url_rest);

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST"); // Cambiado a POST
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setDoOutput(true);

            ObjectMapper mapper = new ObjectMapper();
            String jsonInput = mapper.writeValueAsString(user);

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInput.getBytes("utf-8");
                os.write(input, 0, input.length);
                os.flush();
            }
            int status = connection.getResponseCode();
            InputStream inputStream = (status >= 200 && status < 300)
                    ? connection.getInputStream()
                    : connection.getErrorStream();

            StringBuilder response = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "utf-8"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line.trim());
                }
            }

            String json = response.toString();
            UsuariosDto usuario = mapper.readValue(json, UsuariosDto.class);

            connection.disconnect();
            if (usuario != null) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Usuario Eliminado exitosamente", null));
                return "views/inicioAdmin.xhtml?faces-redirect=true";
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al eliminar Usuario", null));
                return "views/inicioAdmin.xhtml?faces-redirect=true";
            }

        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Peticion fallida comuniquese con Administracion", null));
            return "views/inicioAdmin.xhtml?faces-redirect=true";
        }
    }

    public String actualizarUsuario() throws UnsupportedEncodingException, IOException {

        if (!this.userdto.getEmail().isEmpty() && !this.userdto.getNombres().isEmpty()
                && !this.userdto.getApellidos().isEmpty() && !this.userdto.getUsername().isEmpty()
                && !this.userdto.getPassword().isEmpty() && !this.userdto.getNombreRol().isEmpty()) {
            if(this.userdto.getNombreRol().equalsIgnoreCase("Administrador") || this.userdto.getNombreRol().equalsIgnoreCase("Cliente")){
            if (this.userdto.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$") && !this.userdto.getEmail().contains(" ")) {

                if (this.userdto.getUsername().matches("^[a-zA-Z0-9.#_$]+$") && !this.userdto.getUsername().contains(" ")) {
                    if (this.userdto.getPassword().matches("^[a-zA-Z0-9.#_$]+$") && !this.userdto.getPassword().contains(" ")) {
                        try {
                            HttpURLConnection connection = null;

                            String url_rest = "http://localhost:8084/update";
                            URL url = new URL(url_rest);

                            connection = (HttpURLConnection) url.openConnection();
                            connection.setRequestMethod("POST"); 
                            connection.setRequestProperty("Content-Type", "application/json");
                            connection.setRequestProperty("Accept", "application/json");
                            connection.setConnectTimeout(15000);
                            connection.setReadTimeout(15000);
                            connection.setDoOutput(true);

                            ObjectMapper mapper = new ObjectMapper();
                            String jsonInput = mapper.writeValueAsString(this.userdto);

                            try (OutputStream os = connection.getOutputStream()) {
                                byte[] input = jsonInput.getBytes("utf-8");
                                os.write(input, 0, input.length);
                                os.flush();
                            }
                            int status = connection.getResponseCode();
                            InputStream inputStream = (status >= 200 && status < 300)
                                    ? connection.getInputStream()
                                    : connection.getErrorStream();

                            StringBuilder response = new StringBuilder();
                            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "utf-8"))) {
                                String line;
                                while ((line = reader.readLine()) != null) {
                                    response.append(line.trim());
                                }
                            }

                            String json = response.toString();
                            UsuariosDto usuario = mapper.readValue(json, UsuariosDto.class);

                            connection.disconnect();
                            if (usuario != null) {
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Registros actualizado exitosamente", null));
                                this.userdto = new UsuariosDto();
                                return "views/inicioAdmin.xhtml?faces-redirect=true";
                            } else {
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al Editar Usuario", null));
                               
                                return "views/inicioAdmin.xhtml?faces-redirect=true";
                            }

                        } catch (Exception e) {
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Peticion fallida comuniquese con Administracion", null));
                           
                            return null;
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
            }else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Escriba Cliente o Administrador para el usario por favor, no se permiten otros valores", null));
                return null;
            }

        }
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Llene todos los campos, por favor", null));
        return null;

    }

}
