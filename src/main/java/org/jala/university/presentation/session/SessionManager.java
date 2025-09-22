package org.jala.university.presentation.session;

import org.jala.university.application.dto.UserDto;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.facade.AccountFacade;
import org.jala.university.domain.entity.UserRole;
import org.jala.university.ServiceFactoryExternalPayment;

/**
 * Gestor de sesión para toda la aplicación de pagos externos.
 * Se encarga de almacenar el usuario logueado y, si es CLIENTE, su cuenta asociada.
 * No modifica ni el módulo de cuentas ni el módulo de comunes.
 */
public final class SessionManager {

    /**
     * Almacena el usuario actualmente autenticado.
     */
    private static UserDto currentUser;

    /**
     * Almacena la cuenta asociada al usuario CLIENTE (si existe).
     */
    private static AccountDto currentAccount;

    /**
     * Fachada para buscar cuentas; se inicializa al cargar la clase.
     */
    private static final AccountFacade ACCOUNT_FACADE = ServiceFactoryExternalPayment.accountFacade();

    private SessionManager() {
        // Constructor privado para evitar instanciación
    }

    /**
     * Inicializa la sesión con el usuario dado.
     * Si el rol es CLIENTE, recupera también la cuenta asociada y la almacena.
     *
     * @param user Usuario autenticado (no nulo).
     */
    public static void login(UserDto user) {
        currentUser = user;
        if (currentUser.getRole() == UserRole.CLIENT) {
            currentAccount = ACCOUNT_FACADE.findByUser(currentUser);
        } else {
            currentAccount = null;
        }
    }

    /**
     * Devuelve el usuario actualmente logueado, o null si no hay sesión activa.
     *
     * @return el {@link UserDto} del usuario en sesión, o null si no hay ninguno.
     */
    public static UserDto getCurrentUser() {
        return currentUser;
    }

    /**
     * Devuelve la cuenta asociada al usuario CLIENTE (UserRole.CLIENT),
     * o null para administradores/empleados o si el cliente no tiene cuenta vinculada.
     *
     * @return el {@link AccountDto} de la cuenta activa del cliente, o null en otro caso.
     */
    public static AccountDto getCurrentAccount() {
        return currentAccount;
    }

    /**
     * Comprueba si hay un usuario logueado.
     *
     * @return true si existe un usuario en sesión, false en caso contrario.
     */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Comprueba si el usuario logueado es un CLIENTE.
     *
     * @return true si hay sesión activa y el rol es UserRole.CLIENT, false en otro caso.
     */
    public static boolean isClient() {
        return isLoggedIn() && currentUser.getRole() == UserRole.CLIENT;
    }

    /**
     * Cierra la sesión actual (elimina usuario y cuenta).
     */
    public static void logout() {
        currentUser = null;
        currentAccount = null;
    }
}
