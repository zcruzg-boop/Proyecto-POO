

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import Enumeraciones.CategoriaRepuesto;
import Enumeraciones.EspecialidadTecnico;
import Enumeraciones.EstadoOrden;
import Enumeraciones.FormaPago;
import Enumeraciones.RolUsuario;
import Enumeraciones.TipoCliente;
import Enumeraciones.TipoEquipo;
import Excepciones.AutenticacionException;


public class Main {
    
    private static SistemaCompuTech sistema;
    private static Scanner scanner;
    private static DateTimeFormatter dateFormatter;
    private static UsuarioSistema usuarioActual;
    
    public static void main(String[] args) {
        sistema = SistemaCompuTech.getInstancia();
        scanner = new Scanner(System.in);
        dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        System.out.println("============================================");
        System.out.println("  SISTEMA DE GESTIÓN - COMPUTECH REPAIR");
        System.out.println("============================================");
        System.out.println("Inicializando sistema...");
        
        // Cargar datos de prueba
        cargarDatosPrueba();
        
        // Pantalla de login
        if (iniciarSesion()) {
            mostrarMenuPrincipal();
        }
        
        System.out.println("\nGracias por usar CompuTech Repair. ¡Hasta luego!");
        scanner.close();
    }
    
    /**
     * Carga datos de prueba para verificar el funcionamiento del sistema.
     */
    private static void cargarDatosPrueba() {
        System.out.println("Cargando datos de prueba...");
        
        try {
            // Crear técnicos
            Tecnico tecnico1 = new Tecnico("123456789", "Carlos Martínez", "3101234567", 
                                          "Calle 100 #15-20", "carlos@computech.com", 
                                          LocalDateTime.now().minusMonths(6), "L-V 8:00-18:00");
            tecnico1.agregarEspecialidad(EspecialidadTecnico.HARDWARE);
            tecnico1.agregarEspecialidad(EspecialidadTecnico.REDES);
            
            Tecnico tecnico2 = new Tecnico("987654321", "Ana Rodríguez", "3209876543", 
                                          "Carrera 50 #80-10", "ana@computech.com", 
                                          LocalDateTime.now().minusYears(1), "L-V 8:00-18:00");
            tecnico2.agregarEspecialidad(EspecialidadTecnico.SOFTWARE);
            tecnico2.agregarEspecialidad(EspecialidadTecnico.RECUPERACION_DATOS);
            
            sistema.getTecnicos().add(tecnico1);
            sistema.getTecnicos().add(tecnico2);
            
            // Crear clientes
            Cliente cliente1 = new Cliente("456789123", "María González", "3154567890", 
                                          "Avenida 30 #45-67", "maria@gmail.com", TipoCliente.NATURAL);
            Cliente cliente2 = new Cliente("789123456", "Empresa TechCorp S.A.", "3007894561", 
                                          "Calle 100 #10-20", "info@techcorp.com", TipoCliente.EMPRESA);
            Cliente cliente3 = new Cliente("321654987", "Pedro Ramírez", "3113216549", 
                                          "Carrera 7 #123-45", "pedro@hotmail.com", TipoCliente.NATURAL);
            
            sistema.getClientes().add(cliente1);
            sistema.getClientes().add(cliente2);
            sistema.getClientes().add(cliente3);
            
            // Crear equipos
            Equipo equipo1 = new Equipo("EQ001", TipoEquipo.COMPUTADOR_PORTATIL, "Dell", 
                                       "Inspiron 15", "SN123456", 
                                       "Intel i5, 8GB RAM, 256GB SSD", cliente1);
            Equipo equipo2 = new Equipo("EQ002", TipoEquipo.COMPUTADOR_ESCRITORIO, "HP", 
                                       "EliteDesk 800", "SN789012", 
                                       "Intel i7, 16GB RAM, 512GB SSD", cliente2);
            Equipo equipo3 = new Equipo("EQ003", TipoEquipo.IMPRESORA, "Epson", 
                                       "L3150", "SN345678", 
                                       "Impresora multifuncional, Sistema de tinta continua", cliente1);
            
            sistema.getEquipos().add(equipo1);
            sistema.getEquipos().add(equipo2);
            sistema.getEquipos().add(equipo3);
            
            cliente1.agregarEquipo(equipo1);
            cliente1.agregarEquipo(equipo3);
            cliente2.agregarEquipo(equipo2);
            
            // Crear repuestos
            Repuesto rep1 = new Repuesto("R001", "Disco Duro SSD 240GB", "SSD Kingston 240GB", 
                                        CategoriaRepuesto.DISCO_DURO, "Kingston", "ProveedorTech", 
                                        120000, 180000, 10, 3, "Estante A-1");
            Repuesto rep2 = new Repuesto("R002", "Memoria RAM 8GB DDR4", "RAM Corsair 8GB DDR4", 
                                        CategoriaRepuesto.MEMORIA_RAM, "Corsair", "ProveedorTech", 
                                        80000, 120000, 15, 5, "Estante A-2");
            Repuesto rep3 = new Repuesto("R003", "Fuente de Poder 500W", "EVGA 500W 80+", 
                                        CategoriaRepuesto.FUENTE_PODER, "EVGA", "ProveedorTech", 
                                        90000, 135000, 2, 3, "Estante B-1");
            Repuesto rep4 = new Repuesto("R004", "Pasta Térmica", "Arctic MX-4 4g", 
                                        CategoriaRepuesto.OTRO, "Arctic", "ProveedorTech", 
                                        15000, 25000, 20, 10, "Estante C-1");
            
            sistema.getRepuestos().add(rep1);
            sistema.getRepuestos().add(rep2);
            sistema.getRepuestos().add(rep3);
            sistema.getRepuestos().add(rep4);
            
            // Crear algunas órdenes de reparación de ejemplo
            OrdenReparacion orden1 = new OrdenReparacion(1, LocalDateTime.now().minusDays(2), 
                                                         "No enciende, pantalla negra", cliente1, equipo1);
            orden1.asignarTecnico(tecnico1);
            orden1.setDiagnostico("Fallo en la tarjeta madre. Requiere reemplazo.", 4.0);
            orden1.actualizarEstado(EstadoOrden.EN_REPARACION, "Iniciando reparación");
            orden1.usarRepuesto(rep4, 1);
            
            OrdenReparacion orden2 = new OrdenReparacion(2, LocalDateTime.now().minusDays(1), 
                                                         "Equipo muy lento, se congela constante", cliente2, equipo2);
            orden2.asignarTecnico(tecnico2);
            orden2.actualizarEstado(EstadoOrden.EN_DIAGNOSTICO, "En proceso de diagnóstico");
            
            sistema.getOrdenesReparacion().add(orden1);
            sistema.getOrdenesReparacion().add(orden2);
            
            cliente1.agregarReparacion(orden1);
            cliente2.agregarReparacion(orden2);
            equipo1.agregarReparacion(orden1);
            equipo2.agregarReparacion(orden2);
            
            // Crear usuarios del sistema
            UsuarioSistema admin = new UsuarioSistema("admin", "admin123", RolUsuario.ADMINISTRADOR, 
                                                      new Tecnico("000000000", "Administrador Sistema", 
                                                                 "3000000000", "Calle Principal", 
                                                                 "admin@computech.com", 
                                                                 LocalDateTime.now(), "24/7"));
            UsuarioSistema recepcionista = new UsuarioSistema("recepcion", "recep123", 
                                                              RolUsuario.RECEPCIONISTA, null);
            UsuarioSistema tecnicoUser = new UsuarioSistema("tecnico1", "taller123", 
                                                            RolUsuario.TECNICO, tecnico1);
            
            sistema.getUsuarios().add(admin);
            sistema.getUsuarios().add(recepcionista);
            sistema.getUsuarios().add(tecnicoUser);
            
            System.out.println("Datos de prueba cargados exitosamente.");
            System.out.println("Usuarios disponibles:");
            System.out.println("  Admin: admin/admin123");
            System.out.println("  Recepcionista: recepcion/recep123");
            System.out.println("  Técnico: tecnico1/taller123");
            System.out.println();
            
        } catch (Exception e) {
            System.err.println("Error al cargar datos de prueba: " + e.getMessage());
        }
    }
    
    /**
     * Maneja el proceso de inicio de sesión.
     * @return true si el inicio de sesión fue exitoso
     */
    private static boolean iniciarSesion() {
        System.out.println("\n--- INICIO DE SESIÓN ---");
        int intentos = 3;
        
        while (intentos > 0) {
            System.out.print("Usuario: ");
            String username = scanner.nextLine().trim();
            System.out.print("Contraseña: ");
            String password = scanner.nextLine();
            
            try {
                usuarioActual = autenticarUsuario(username, password);
                if (usuarioActual != null) {
                    System.out.println("\n¡Bienvenido " + usuarioActual.getUsername() + "!");
                    System.out.println("Rol: " + usuarioActual.getRol().getDescripcion());
                    
                    // Verificar alertas de stock al iniciar sesión
                    if (usuarioActual.getRol() == RolUsuario.ADMINISTRADOR || 
                        usuarioActual.getRol() == RolUsuario.TECNICO) {
                        mostrarAlertasStock();
                    }
                    
                    return true;
                }
            } catch (AutenticacionException e) {
                System.out.println("Error: " + e.getMessage());
            }
            
            intentos--;
            if (intentos > 0) {
                System.out.println("Intentos restantes: " + intentos);
            }
        }
        
        System.out.println("Número máximo de intentos alcanzado. Saliendo del sistema.");
        return false;
    }
    
    /**
     * Autentica un usuario contra el sistema.
     */
    private static UsuarioSistema autenticarUsuario(String username, String password) 
            throws AutenticacionException {
        
        if (username.isEmpty() || password.isEmpty()) {
            throw new AutenticacionException("Usuario y contraseña son obligatorios.");
        }
        
        Optional<UsuarioSistema> usuario = sistema.getUsuarios().stream()
            .filter(u -> u.getUsername().equals(username) && u.autenticar(password))
            .findFirst();
        
        if (usuario.isPresent()) {
            return usuario.get();
        } else {
            throw new AutenticacionException("Usuario o contraseña incorrectos.");
        }
    }
    
    /**
     * Muestra alertas de repuestos con stock bajo.
     */
    private static void mostrarAlertasStock() {
        List<Repuesto> stockBajo = sistema.getRepuestos().stream()
            .filter(Repuesto::tieneStockBajo)
            .collect(Collectors.toList());
        
        if (!stockBajo.isEmpty()) {
            System.out.println("\n⚠️  ALERTAS DE STOCK BAJO:");
            System.out.println("─".repeat(60));
            for (Repuesto rep : stockBajo) {
                System.out.printf("⚠️  %s - %s | Stock: %d (Mínimo: %d)%n", 
                                 rep.getCodigo(), rep.getNombre(), 
                                 rep.getStockActual(), rep.getStockMinimo());
            }
            System.out.println("─".repeat(60));
        }
    }
    
    /**
     * Muestra el menú principal según el rol del usuario.
     */
    private static void mostrarMenuPrincipal() {
        boolean salir = false;
        
        while (!salir) {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("  MENÚ PRINCIPAL - COMPUTECH REPAIR");
            System.out.println("=".repeat(60));
            System.out.println("Usuario: " + usuarioActual.getUsername() + 
                             " | Rol: " + usuarioActual.getRol().getDescripcion());
            System.out.println("─".repeat(60));
            
            // Opciones comunes para todos los roles
            System.out.println("1. Gestión de Clientes");
            System.out.println("2. Gestión de Equipos");
            
            // Opciones según rol
            switch (usuarioActual.getRol()) {
                case ADMINISTRADOR:
                    System.out.println("3. Gestión de Técnicos");
                    System.out.println("4. Gestión de Repuestos");
                    System.out.println("5. Gestión de Órdenes de Reparación");
                    System.out.println("6. Facturación y Reportes");
                    System.out.println("7. Alertas de Stock");
                    System.out.println("8. Gestión de Usuarios");
                    break;
                    
                case TECNICO:
                    System.out.println("3. Gestión de Repuestos (consulta)");
                    System.out.println("4. Gestión de Órdenes de Reparación");
                    System.out.println("5. Bitácora de Reparación");
                    break;
                    
                case RECEPCIONISTA:
                    System.out.println("3. Gestión de Repuestos (consulta)");
                    System.out.println("4. Crear Orden de Reparación");
                    System.out.println("5. Facturación");
                    break;
            }
            
            System.out.println("0. Cerrar Sesión");
            System.out.println("─".repeat(60));
            System.out.print("Seleccione una opción: ");
            
            try {
                int opcion = Integer.parseInt(scanner.nextLine());
                
                if (opcion == 0) {
                    salir = true;
                    System.out.println("Cerrando sesión...");
                    usuarioActual = null;
                } else {
                    procesarOpcionMenu(opcion);
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Debe ingresar un número válido.");
            }
        }
    }
    
    /**
     * Procesa la opción seleccionada del menú principal.
     */
    private static void procesarOpcionMenu(int opcion) {
        switch (opcion) {
            case 1:
                menuGestionClientes();
                break;
            case 2:
                menuGestionEquipos();
                break;
            case 3:
                if (usuarioActual.getRol() == RolUsuario.ADMINISTRADOR) {
                    menuGestionTecnicos();
                } else {
                    consultarRepuestos();
                }
                break;
            case 4:
                if (usuarioActual.getRol() == RolUsuario.ADMINISTRADOR) {
                    menuGestionRepuestos();
                } else if (usuarioActual.getRol() == RolUsuario.TECNICO) {
                    menuGestionOrdenes();
                } else if (usuarioActual.getRol() == RolUsuario.RECEPCIONISTA) {
                    crearOrdenReparacion();
                }
                break;
            case 5:
                if (usuarioActual.getRol() == RolUsuario.ADMINISTRADOR) {
                    menuGestionOrdenes();
                } else if (usuarioActual.getRol() == RolUsuario.TECNICO) {
                    menuBitacora();
                } else if (usuarioActual.getRol() == RolUsuario.RECEPCIONISTA) {
                    menuFacturacion();
                }
                break;
            case 6:
                if (usuarioActual.getRol() == RolUsuario.ADMINISTRADOR) {
                    menuFacturacionReportes();
                }
                break;
            case 7:
                if (usuarioActual.getRol() == RolUsuario.ADMINISTRADOR) {
                    mostrarAlertasStock();
                }
                break;
            case 8:
                if (usuarioActual.getRol() == RolUsuario.ADMINISTRADOR) {
                    menuGestionUsuarios();
                }
                break;
            default:
                System.out.println("Opción no válida. Intente de nuevo.");
        }
    }
    
    // ============ MÓDULO DE CLIENTES ============
    
    /**
     * Menú de gestión de clientes.
     */
    private static void menuGestionClientes() {
        boolean volver = false;
        
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE CLIENTES ---");
            System.out.println("1. Registrar nuevo cliente");
            System.out.println("2. Consultar clientes");
            System.out.println("3. Actualizar cliente");
            System.out.println("4. Eliminar cliente");
            System.out.println("5. Buscar cliente por cédula");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");
            
            try {
                int opcion = Integer.parseInt(scanner.nextLine());
                
                switch (opcion) {
                    case 1: registrarCliente(); break;
                    case 2: consultarClientes(); break;
                    case 3: actualizarCliente(); break;
                    case 4: eliminarCliente(); break;
                    case 5: buscarClientePorCedula(); break;
                    case 0: volver = true; break;
                    default: System.out.println("Opción no válida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Debe ingresar un número.");
            }
        }
    }
    
    /**
     * Registra un nuevo cliente en el sistema.
     */
    private static void registrarCliente() {
        System.out.println("\n--- REGISTRAR NUEVO CLIENTE ---");
        
        try {
            System.out.print("Cédula/NIT: ");
            String cedula = scanner.nextLine().trim();
            
            // Verificar si ya existe
            if (buscarClientePorCedula(cedula) != null) {
                System.out.println("Error: Ya existe un cliente con esta cédula/NIT.");
                return;
            }
            
            System.out.print("Nombre completo/Razón social: ");
            String nombre = scanner.nextLine().trim();
            
            System.out.print("Teléfono: ");
            String telefono = scanner.nextLine().trim();
            
            System.out.print("Dirección: ");
            String direccion = scanner.nextLine().trim();
            
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            
            System.out.println("Tipo de cliente:");
            System.out.println("1. Persona Natural");
            System.out.println("2. Empresa");
            System.out.print("Seleccione: ");
            int tipo = Integer.parseInt(scanner.nextLine());
            
            TipoCliente tipoCliente = (tipo == 2) ? TipoCliente.EMPRESA : TipoCliente.NATURAL;
            
            Cliente nuevoCliente = new Cliente(cedula, nombre, telefono, direccion, email, tipoCliente);
            
            if (nuevoCliente.validarDatos()) {
                sistema.getClientes().add(nuevoCliente);
                System.out.println("✅ Cliente registrado exitosamente.");
                System.out.println("Fecha de registro: " + nuevoCliente.getFechaRegistro().format(dateFormatter));
            } else {
                System.out.println("❌ Error: Datos del cliente no válidos.");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("Error: Tipo de cliente no válido.");
        } catch (Exception e) {
            System.out.println("Error al registrar cliente: " + e.getMessage());
        }
    }
    
    /**
     * Consulta y muestra todos los clientes registrados.
     */
    private static void consultarClientes() {
        System.out.println("\n--- LISTA DE CLIENTES ---");
        
        if (sistema.getClientes().isEmpty()) {
            System.out.println("No hay clientes registrados en el sistema.");
            return;
        }
        
        System.out.println("─".repeat(100));
        System.out.printf("%-15s %-30s %-15s %-10s %-25s%n", 
                         "CÉDULA", "NOMBRE", "TELÉFONO", "TIPO", "EMAIL");
        System.out.println("─".repeat(100));
        
        for (Cliente cliente : sistema.getClientes()) {
            System.out.printf("%-15s %-30s %-15s %-10s %-25s%n",
                            cliente.getCedula(),
                            limitarTexto(cliente.getNombreCompleto(), 30),
                            cliente.getTelefono(),
                            cliente.getTipoCliente().getDescripcion(),
                            cliente.getEmail());
        }
        System.out.println("─".repeat(100));
        System.out.println("Total de clientes: " + sistema.getClientes().size());
    }
    
    /**
     * Actualiza los datos de un cliente existente.
     */
    private static void actualizarCliente() {
        System.out.println("\n--- ACTUALIZAR CLIENTE ---");
        System.out.print("Ingrese la cédula/NIT del cliente a actualizar: ");
        String cedula = scanner.nextLine().trim();
        
        Cliente cliente = buscarClientePorCedula(cedula);
        if (cliente == null) {
            System.out.println("Error: Cliente no encontrado.");
            return;
        }
        
        System.out.println("\nDatos actuales del cliente:");
        System.out.println("Nombre: " + cliente.getNombreCompleto());
        System.out.println("Teléfono: " + cliente.getTelefono());
        System.out.println("Dirección: " + cliente.getDireccion());
        System.out.println("Email: " + cliente.getEmail());
        
        System.out.println("\nIngrese los nuevos datos (ENTER para mantener actual):");
        
        System.out.print("Nuevo nombre [" + cliente.getNombreCompleto() + "]: ");
        String nombre = scanner.nextLine().trim();
        if (!nombre.isEmpty()) cliente.setNombreCompleto(nombre);
        
        System.out.print("Nuevo teléfono [" + cliente.getTelefono() + "]: ");
        String telefono = scanner.nextLine().trim();
        if (!telefono.isEmpty()) cliente.setTelefono(telefono);
        
        System.out.print("Nueva dirección [" + cliente.getDireccion() + "]: ");
        String direccion = scanner.nextLine().trim();
        if (!direccion.isEmpty()) cliente.setDireccion(direccion);
        
        System.out.print("Nuevo email [" + cliente.getEmail() + "]: ");
        String email = scanner.nextLine().trim();
        if (!email.isEmpty()) cliente.setEmail(email);
        
        if (cliente.validarDatos()) {
            System.out.println("✅ Cliente actualizado exitosamente.");
        } else {
            System.out.println("❌ Error: Datos no válidos.");
        }
    }
    
    /**
     * Elimina un cliente del sistema.
     */
    private static void eliminarCliente() {
        System.out.println("\n--- ELIMINAR CLIENTE ---");
        System.out.print("Ingrese la cédula/NIT del cliente a eliminar: ");
        String cedula = scanner.nextLine().trim();
        
        Cliente cliente = buscarClientePorCedula(cedula);
        if (cliente == null) {
            System.out.println("Error: Cliente no encontrado.");
            return;
        }
        
        System.out.println("Cliente: " + cliente.getNombreCompleto());
        System.out.print("¿Está seguro de eliminar este cliente? (S/N): ");
        String confirmacion = scanner.nextLine().trim();
        
        if (confirmacion.equalsIgnoreCase("S")) {
            sistema.getClientes().remove(cliente);
            System.out.println("✅ Cliente eliminado exitosamente.");
        } else {
            System.out.println("Operación cancelada.");
        }
    }
    
    /**
     * Busca un cliente por su cédula.
     */
    private static void buscarClientePorCedula() {
        System.out.println("\n--- BUSCAR CLIENTE ---");
        System.out.print("Ingrese la cédula/NIT del cliente: ");
        String cedula = scanner.nextLine().trim();
        
        Cliente cliente = buscarClientePorCedula(cedula);
        if (cliente != null) {
            System.out.println("\n✅ Cliente encontrado:");
            System.out.println("─".repeat(50));
            System.out.println("Cédula: " + cliente.getCedula());
            System.out.println("Nombre: " + cliente.getNombreCompleto());
            System.out.println("Teléfono: " + cliente.getTelefono());
            System.out.println("Dirección: " + cliente.getDireccion());
            System.out.println("Email: " + cliente.getEmail());
            System.out.println("Tipo: " + cliente.getTipoCliente().getDescripcion());
            System.out.println("Fecha registro: " + cliente.getFechaRegistro().format(dateFormatter));
            System.out.println("Equipos registrados: " + cliente.getEquipos().size());
            System.out.println("─".repeat(50));
        } else {
            System.out.println("❌ Cliente no encontrado.");
        }
    }
    
    /**
     * Busca un cliente por cédula (método auxiliar).
     */
    private static Cliente buscarClientePorCedula(String cedula) {
        return sistema.getClientes().stream()
            .filter(c -> c.getCedula().equals(cedula))
            .findFirst()
            .orElse(null);
    }
    
    // ============ MÓDULO DE EQUIPOS ============
    
    /**
     * Menú de gestión de equipos.
     */
    private static void menuGestionEquipos() {
        boolean volver = false;
        
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE EQUIPOS ---");
            System.out.println("1. Registrar nuevo equipo");
            System.out.println("2. Consultar equipos");
            System.out.println("3. Buscar equipo por número de serie");
            System.out.println("4. Ver equipos de un cliente");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");
            
            try {
                int opcion = Integer.parseInt(scanner.nextLine());
                
                switch (opcion) {
                    case 1: registrarEquipo(); break;
                    case 2: consultarEquipos(); break;
                    case 3: buscarEquipoPorSerie(); break;
                    case 4: verEquiposCliente(); break;
                    case 0: volver = true; break;
                    default: System.out.println("Opción no válida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Debe ingresar un número.");
            }
        }
    }
    
    /**
     * Registra un nuevo equipo en el sistema.
     */
    private static void registrarEquipo() {
        System.out.println("\n--- REGISTRAR NUEVO EQUIPO ---");
        
        try {
            // Buscar cliente propietario
            System.out.print("Cédula del cliente propietario: ");
            String cedulaCliente = scanner.nextLine().trim();
            
            Cliente propietario = buscarClientePorCedula(cedulaCliente);
            if (propietario == null) {
                System.out.println("Error: Cliente no encontrado. Registre al cliente primero.");
                return;
            }
            
            System.out.println("Propietario: " + propietario.getNombreCompleto());
            
            // Generar ID del equipo
            String id = "EQ" + String.format("%03d", sistema.getEquipos().size() + 1);
            
            System.out.println("\nTipos de equipo disponibles:");
            for (TipoEquipo tipo : TipoEquipo.values()) {
                System.out.println((tipo.ordinal() + 1) + ". " + tipo.getDescripcion());
            }
            System.out.print("Seleccione el tipo: ");
            int tipoSeleccionado = Integer.parseInt(scanner.nextLine()) - 1;
            TipoEquipo tipo = TipoEquipo.values()[tipoSeleccionado];
            
            System.out.print("Marca: ");
            String marca = scanner.nextLine().trim();
            
            System.out.print("Modelo: ");
            String modelo = scanner.nextLine().trim();
            
            System.out.print("Número de serie: ");
            String numeroSerie = scanner.nextLine().trim();
            
            // Verificar número de serie único
            if (buscarEquipoPorSerie(numeroSerie) != null) {
                System.out.println("Error: Ya existe un equipo con ese número de serie.");
                return;
            }
            
            System.out.print("Especificaciones técnicas: ");
            String especificaciones = scanner.nextLine().trim();
            
            Equipo nuevoEquipo = new Equipo(id, tipo, marca, modelo, numeroSerie, 
                                           especificaciones, propietario);
            
            if (nuevoEquipo.validarDatos()) {
                sistema.getEquipos().add(nuevoEquipo);
                propietario.agregarEquipo(nuevoEquipo);
                System.out.println("✅ Equipo registrado exitosamente. ID: " + id);
            } else {
                System.out.println("❌ Error: Datos del equipo no válidos.");
            }
            
        } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            System.out.println("Error: Selección de tipo no válida.");
        }
    }
    
    /**
     * Consulta todos los equipos registrados.
     */
    private static void consultarEquipos() {
        System.out.println("\n--- LISTA DE EQUIPOS ---");
        
        if (sistema.getEquipos().isEmpty()) {
            System.out.println("No hay equipos registrados.");
            return;
        }
        
        System.out.println("─".repeat(100));
        System.out.printf("%-8s %-20s %-15s %-15s %-15s %-20s%n", 
                         "ID", "TIPO", "MARCA", "MODELO", "SERIE", "PROPIETARIO");
        System.out.println("─".repeat(100));
        
        for (Equipo equipo : sistema.getEquipos()) {
            System.out.printf("%-8s %-20s %-15s %-15s %-15s %-20s%n",
                            equipo.getId(),
                            limitarTexto(equipo.getTipo().getDescripcion(), 20),
                            limitarTexto(equipo.getMarca(), 15),
                            limitarTexto(equipo.getModelo(), 15),
                            equipo.getNumeroSerie(),
                            limitarTexto(equipo.getPropietario().getNombreCompleto(), 20));
        }
        System.out.println("─".repeat(100));
        System.out.println("Total de equipos: " + sistema.getEquipos().size());
    }
    
    /**
     * Busca un equipo por número de serie.
     */
    private static void buscarEquipoPorSerie() {
        System.out.print("Ingrese el número de serie: ");
        String serie = scanner.nextLine().trim();
        
        Equipo equipo = buscarEquipoPorSerie(serie);
        if (equipo != null) {
            System.out.println("\n✅ Equipo encontrado:");
            System.out.println("─".repeat(50));
            System.out.println("ID: " + equipo.getId());
            System.out.println("Tipo: " + equipo.getTipo().getDescripcion());
            System.out.println("Marca: " + equipo.getMarca());
            System.out.println("Modelo: " + equipo.getModelo());
            System.out.println("Serie: " + equipo.getNumeroSerie());
            System.out.println("Especificaciones: " + equipo.getEspecificaciones());
            System.out.println("Propietario: " + equipo.getPropietario().getNombreCompleto());
            System.out.println("Fecha ingreso: " + equipo.getFechaIngreso().format(dateFormatter));
            System.out.println("─".repeat(50));
        } else {
            System.out.println("❌ Equipo no encontrado.");
        }
    }
    
    /**
     * Muestra los equipos de un cliente específico.
     */
    private static void verEquiposCliente() {
        System.out.print("Ingrese la cédula del cliente: ");
        String cedula = scanner.nextLine().trim();
        
        Cliente cliente = buscarClientePorCedula(cedula);
        if (cliente == null) {
            System.out.println("Error: Cliente no encontrado.");
            return;
        }
        
        List<Equipo> equiposCliente = cliente.getEquipos();
        System.out.println("\nEquipos de " + cliente.getNombreCompleto() + ":");
        
        if (equiposCliente.isEmpty()) {
            System.out.println("El cliente no tiene equipos registrados.");
            return;
        }
        
        for (Equipo eq : equiposCliente) {
            System.out.println("  • " + eq.getId() + " - " + eq.getMarca() + " " + eq.getModelo() + 
                             " (Serie: " + eq.getNumeroSerie() + ")");
        }
    }
    
    /**
     * Busca equipo por número de serie (método auxiliar).
     */
    private static Equipo buscarEquipoPorSerie(String numeroSerie) {
        return sistema.getEquipos().stream()
            .filter(e -> e.getNumeroSerie().equals(numeroSerie))
            .findFirst()
            .orElse(null);
    }
    
    // ============ MÓDULO DE TÉCNICOS ============
    
    /**
     * Menú de gestión de técnicos (solo administrador).
     */
    private static void menuGestionTecnicos() {
        boolean volver = false;
        
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE TÉCNICOS ---");
            System.out.println("1. Registrar nuevo técnico");
            System.out.println("2. Consultar técnicos");
            System.out.println("3. Actualizar técnico");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");
            
            try {
                int opcion = Integer.parseInt(scanner.nextLine());
                
                switch (opcion) {
                    case 1: registrarTecnico(); break;
                    case 2: consultarTecnicos(); break;
                    case 3: actualizarTecnico(); break;
                    case 0: volver = true; break;
                    default: System.out.println("Opción no válida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Debe ingresar un número.");
            }
        }
    }
    
    /**
     * Registra un nuevo técnico.
     */
    private static void registrarTecnico() {
        System.out.println("\n--- REGISTRAR NUEVO TÉCNICO ---");
        
        System.out.print("Cédula: ");
        String cedula = scanner.nextLine().trim();
        
        System.out.print("Nombre completo: ");
        String nombre = scanner.nextLine().trim();
        
        System.out.print("Teléfono: ");
        String telefono = scanner.nextLine().trim();
        
        System.out.print("Dirección: ");
        String direccion = scanner.nextLine().trim();
        
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        
        System.out.print("Horario de trabajo (ej: L-V 8:00-18:00): ");
        String horario = scanner.nextLine().trim();
        
        Tecnico nuevoTecnico = new Tecnico(cedula, nombre, telefono, direccion, email, 
                                           LocalDateTime.now(), horario);
        
        // Seleccionar especialidades
        System.out.println("\nEspecialidades disponibles:");
        for (EspecialidadTecnico esp : EspecialidadTecnico.values()) {
            System.out.println((esp.ordinal() + 1) + ". " + esp.getDescripcion());
        }
        System.out.println("0. Terminar selección");
        
        boolean agregando = true;
        while (agregando) {
            System.out.print("Seleccione especialidad (0 para terminar): ");
            int sel = Integer.parseInt(scanner.nextLine());
            
            if (sel == 0) {
                agregando = false;
            } else if (sel > 0 && sel <= EspecialidadTecnico.values().length) {
                nuevoTecnico.agregarEspecialidad(EspecialidadTecnico.values()[sel - 1]);
                System.out.println("Especialidad agregada.");
            } else {
                System.out.println("Selección no válida.");
            }
        }
        
        if (nuevoTecnico.validarDatos()) {
            sistema.getTecnicos().add(nuevoTecnico);
            System.out.println("✅ Técnico registrado exitosamente.");
        } else {
            System.out.println("❌ Error: Datos del técnico no válidos.");
        }
    }
    
    /**
     * Consulta todos los técnicos registrados.
     */
    private static void consultarTecnicos() {
        System.out.println("\n--- LISTA DE TÉCNICOS ---");
        
        if (sistema.getTecnicos().isEmpty()) {
            System.out.println("No hay técnicos registrados.");
            return;
        }
        
        for (Tecnico tec : sistema.getTecnicos()) {
            System.out.println("─".repeat(50));
            System.out.println("Cédula: " + tec.getCedula());
            System.out.println("Nombre: " + tec.getNombreCompleto());
            System.out.println("Horario: " + tec.getHorarioTrabajo());
            System.out.print("Especialidades: ");
            tec.getEspecialidades().forEach(e -> System.out.print(e.getDescripcion() + " "));
            System.out.println();
        }
    }
    
    /**
     * Actualiza datos de un técnico.
     */
    private static void actualizarTecnico() {
        System.out.print("Ingrese la cédula del técnico a actualizar: ");
        String cedula = scanner.nextLine().trim();
        
        Optional<Tecnico> tecnicoOpt = sistema.getTecnicos().stream()
            .filter(t -> t.getCedula().equals(cedula))
            .findFirst();
        
        if (!tecnicoOpt.isPresent()) {
            System.out.println("Error: Técnico no encontrado.");
            return;
        }
        
        Tecnico tecnico = tecnicoOpt.get();
        System.out.println("Actualizando técnico: " + tecnico.getNombreCompleto());
        
        System.out.print("Nuevo horario [" + tecnico.getHorarioTrabajo() + "]: ");
        String horario = scanner.nextLine().trim();
        if (!horario.isEmpty()) tecnico.setHorarioTrabajo(horario);
        
        System.out.println("✅ Técnico actualizado.");
    }
    
    // ============ MÓDULO DE REPUESTOS ============
    
    /**
     * Menú de gestión de repuestos.
     */
    private static void menuGestionRepuestos() {
        boolean volver = false;
        
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE REPUESTOS ---");
            System.out.println("1. Registrar nuevo repuesto");
            System.out.println("2. Consultar inventario");
            System.out.println("3. Registrar entrada de inventario");
            System.out.println("4. Actualizar repuesto");
            System.out.println("5. Ver alertas de stock bajo");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");
            
            try {
                int opcion = Integer.parseInt(scanner.nextLine());
                
                switch (opcion) {
                    case 1: registrarRepuesto(); break;
                    case 2: consultarRepuestos(); break;
                    case 3: registrarEntradaInventario(); break;
                    case 4: actualizarRepuesto(); break;
                    case 5: mostrarAlertasStock(); break;
                    case 0: volver = true; break;
                    default: System.out.println("Opción no válida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Debe ingresar un número.");
            }
        }
    }
    
    /**
     * Registra un nuevo repuesto.
     */
    private static void registrarRepuesto() {
        System.out.println("\n--- REGISTRAR NUEVO REPUESTO ---");
        
        System.out.print("Código interno: ");
        String codigo = scanner.nextLine().trim();
        
        // Verificar código único
        if (buscarRepuestoPorCodigo(codigo) != null) {
            System.out.println("Error: Ya existe un repuesto con ese código.");
            return;
        }
        
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine().trim();
        
        System.out.print("Descripción: ");
        String descripcion = scanner.nextLine().trim();
        
        System.out.println("\nCategorías disponibles:");
        for (CategoriaRepuesto cat : CategoriaRepuesto.values()) {
            System.out.println((cat.ordinal() + 1) + ". " + cat.getDescripcion());
        }
        System.out.print("Seleccione categoría: ");
        int catSel = Integer.parseInt(scanner.nextLine()) - 1;
        CategoriaRepuesto categoria = CategoriaRepuesto.values()[catSel];
        
        System.out.print("Marca: ");
        String marca = scanner.nextLine().trim();
        
        System.out.print("Proveedor: ");
        String proveedor = scanner.nextLine().trim();
        
        System.out.print("Precio de compra: $");
        double precioCompra = Double.parseDouble(scanner.nextLine());
        
        System.out.print("Precio de venta: $");
        double precioVenta = Double.parseDouble(scanner.nextLine());
        
        System.out.print("Stock inicial: ");
        int stock = Integer.parseInt(scanner.nextLine());
        
        System.out.print("Stock mínimo: ");
        int stockMinimo = Integer.parseInt(scanner.nextLine());
        
        System.out.print("Ubicación en bodega: ");
        String ubicacion = scanner.nextLine().trim();
        
        Repuesto nuevoRepuesto = new Repuesto(codigo, nombre, descripcion, categoria, 
                                              marca, proveedor, precioCompra, precioVenta, 
                                              stock, stockMinimo, ubicacion);
        
        if (nuevoRepuesto.validarDatos()) {
            sistema.getRepuestos().add(nuevoRepuesto);
            System.out.println("✅ Repuesto registrado exitosamente.");
        } else {
            System.out.println("❌ Error: Datos del repuesto no válidos.");
        }
    }
    
    /**
     * Consulta el inventario de repuestos.
     */
    private static void consultarRepuestos() {
        System.out.println("\n--- INVENTARIO DE REPUESTOS ---");
        
        if (sistema.getRepuestos().isEmpty()) {
            System.out.println("No hay repuestos en el inventario.");
            return;
        }
        
        System.out.println("─".repeat(100));
        System.out.printf("%-8s %-25s %-10s %-10s %-10s %s%n", 
                         "CÓDIGO", "NOMBRE", "STOCK", "MÍNIMO", "PRECIO", "ESTADO");
        System.out.println("─".repeat(100));
        
        for (Repuesto rep : sistema.getRepuestos()) {
            String estado = rep.tieneStockBajo() ? "⚠️ BAJO" : "✅ OK";
            System.out.printf("%-8s %-25s %-10d %-10d $%-9.2f %s%n",
                            rep.getCodigo(),
                            limitarTexto(rep.getNombre(), 25),
                            rep.getStockActual(),
                            rep.getStockMinimo(),
                            rep.getPrecioVenta(),
                            estado);
        }
        System.out.println("─".repeat(100));
    }
    
    /**
     * Registra entrada de inventario (compra de repuestos).
     */
    private static void registrarEntradaInventario() {
        System.out.println("\n--- REGISTRAR ENTRADA DE INVENTARIO ---");
        System.out.print("Código del repuesto: ");
        String codigo = scanner.nextLine().trim();
        
        Repuesto repuesto = buscarRepuestoPorCodigo(codigo);
        if (repuesto == null) {
            System.out.println("Error: Repuesto no encontrado.");
            return;
        }
        
        System.out.println("Repuesto: " + repuesto.getNombre());
        System.out.println("Stock actual: " + repuesto.getStockActual());
        System.out.print("Cantidad a ingresar: ");
        int cantidad = Integer.parseInt(scanner.nextLine());
        
        System.out.print("Nuevo precio de compra [$" + repuesto.getPrecioCompra() + "]: ");
        String precioStr = scanner.nextLine().trim();
        if (!precioStr.isEmpty()) {
            repuesto.setPrecioCompra(Double.parseDouble(precioStr));
        }
        
        if (cantidad > 0) {
            repuesto.incrementarStock(cantidad);
            System.out.println("✅ Entrada registrada. Nuevo stock: " + repuesto.getStockActual());
        } else {
            System.out.println("Error: La cantidad debe ser mayor a 0.");
        }
    }
    
    /**
     * Actualiza datos de un repuesto.
     */
    private static void actualizarRepuesto() {
        System.out.print("Código del repuesto a actualizar: ");
        String codigo = scanner.nextLine().trim();
        
        Repuesto repuesto = buscarRepuestoPorCodigo(codigo);
        if (repuesto == null) {
            System.out.println("Error: Repuesto no encontrado.");
            return;
        }
        
        System.out.print("Nuevo precio de venta [$" + repuesto.getPrecioVenta() + "]: ");
        String precioStr = scanner.nextLine().trim();
        if (!precioStr.isEmpty()) {
            repuesto.setPrecioVenta(Double.parseDouble(precioStr));
        }
        
        System.out.print("Nuevo stock mínimo [" + repuesto.getStockMinimo() + "]: ");
        String stockMinStr = scanner.nextLine().trim();
        if (!stockMinStr.isEmpty()) {
            repuesto.setStockMinimo(Integer.parseInt(stockMinStr));
        }
        
        System.out.println("✅ Repuesto actualizado.");
    }
    
    /**
     * Busca un repuesto por código (método auxiliar).
     */
    private static Repuesto buscarRepuestoPorCodigo(String codigo) {
        return sistema.getRepuestos().stream()
            .filter(r -> r.getCodigo().equals(codigo))
            .findFirst()
            .orElse(null);
    }
    
    // ============ MÓDULO DE ÓRDENES DE REPARACIÓN ============
    
    /**
     * Menú de gestión de órdenes de reparación.
     */
    private static void menuGestionOrdenes() {
        boolean volver = false;
        
        while (!volver) {
            System.out.println("\n--- GESTIÓN DE ÓRDENES DE REPARACIÓN ---");
            System.out.println("1. Crear nueva orden");
            System.out.println("2. Consultar órdenes");
            System.out.println("3. Ver órdenes por estado");
            System.out.println("4. Actualizar estado de orden");
            System.out.println("5. Registrar diagnóstico");
            System.out.println("6. Asignar técnico");
            System.out.println("7. Registrar uso de repuestos");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");
            
            try {
                int opcion = Integer.parseInt(scanner.nextLine());
                
                switch (opcion) {
                    case 1: crearOrdenReparacion(); break;
                    case 2: consultarOrdenes(); break;
                    case 3: verOrdenesPorEstado(); break;
                    case 4: actualizarEstadoOrden(); break;
                    case 5: registrarDiagnostico(); break;
                    case 6: asignarTecnicoOrden(); break;
                    case 7: registrarUsoRepuestos(); break;
                    case 0: volver = true; break;
                    default: System.out.println("Opción no válida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Debe ingresar un número.");
            }
        }
    }
    
    /**
     * Crea una nueva orden de reparación.
     */
    private static void crearOrdenReparacion() {
        System.out.println("\n--- CREAR ORDEN DE REPARACIÓN ---");
        
        try {
            // Seleccionar cliente
            System.out.print("Cédula del cliente: ");
            String cedula = scanner.nextLine().trim();
            Cliente cliente = buscarClientePorCedula(cedula);
            
            if (cliente == null) {
                System.out.println("Error: Cliente no encontrado.");
                return;
            }
            
            System.out.println("Cliente: " + cliente.getNombreCompleto());
            
            // Seleccionar equipo
            List<Equipo> equiposCliente = cliente.getEquipos();
            if (equiposCliente.isEmpty()) {
                System.out.println("El cliente no tiene equipos registrados.");
                return;
            }
            
            System.out.println("\nEquipos del cliente:");
            for (int i = 0; i < equiposCliente.size(); i++) {
                Equipo eq = equiposCliente.get(i);
                System.out.printf("%d. %s %s (Serie: %s)%n", 
                                 i + 1, eq.getMarca(), eq.getModelo(), eq.getNumeroSerie());
            }
            System.out.print("Seleccione el equipo: ");
            int eqIndex = Integer.parseInt(scanner.nextLine()) - 1;
            
            if (eqIndex < 0 || eqIndex >= equiposCliente.size()) {
                System.out.println("Error: Selección no válida.");
                return;
            }
            
            Equipo equipo = equiposCliente.get(eqIndex);
            
            System.out.print("Problema reportado por el cliente: ");
            String problema = scanner.nextLine().trim();
            
            int idOrden = sistema.getOrdenesReparacion().size() + 1;
            OrdenReparacion nuevaOrden = new OrdenReparacion(idOrden, LocalDateTime.now(), 
                                                              problema, cliente, equipo);
            
            sistema.getOrdenesReparacion().add(nuevaOrden);
            cliente.agregarReparacion(nuevaOrden);
            equipo.agregarReparacion(nuevaOrden);
            
            System.out.println("✅ Orden de reparación #" + idOrden + " creada exitosamente.");
            System.out.println("Estado inicial: " + nuevaOrden.getEstado().getDescripcion());
            
        } catch (NumberFormatException e) {
            System.out.println("Error: Entrada no válida.");
        }
    }
    
    /**
     * Consulta todas las órdenes de reparación.
     */
    private static void consultarOrdenes() {
        System.out.println("\n--- ÓRDENES DE REPARACIÓN ---");
        
        if (sistema.getOrdenesReparacion().isEmpty()) {
            System.out.println("No hay órdenes registradas.");
            return;
        }
        
        System.out.println("─".repeat(100));
        System.out.printf("%-5s %-15s %-20s %-25s %-20s%n", 
                         "ID", "FECHA", "CLIENTE", "EQUIPO", "ESTADO");
        System.out.println("─".repeat(100));
        
        for (OrdenReparacion orden : sistema.getOrdenesReparacion()) {
            System.out.printf("%-5d %-15s %-20s %-25s %-20s%n",
                            orden.getId(),
                            orden.getFechaIngreso().format(dateFormatter),
                            limitarTexto(orden.getCliente().getNombreCompleto(), 20),
                            limitarTexto(orden.getEquipo().getMarca() + " " + orden.getEquipo().getModelo(), 25),
                            orden.getEstado().getDescripcion());
        }
        System.out.println("─".repeat(100));
    }
    
    /**
     * Filtra órdenes por estado.
     */
    private static void verOrdenesPorEstado() {
        System.out.println("\nEstados disponibles:");
        for (EstadoOrden estado : EstadoOrden.values()) {
            System.out.println((estado.ordinal() + 1) + ". " + estado.getDescripcion());
        }
        System.out.print("Seleccione estado: ");
        
        try {
            int sel = Integer.parseInt(scanner.nextLine()) - 1;
            EstadoOrden estadoSeleccionado = EstadoOrden.values()[sel];
            
            List<OrdenReparacion> filtradas = sistema.getOrdenesReparacion().stream()
                .filter(o -> o.getEstado() == estadoSeleccionado)
                .collect(Collectors.toList());
            
            System.out.println("\nÓrdenes en estado: " + estadoSeleccionado.getDescripcion());
            if (filtradas.isEmpty()) {
                System.out.println("No hay órdenes en este estado.");
            } else {
                for (OrdenReparacion orden : filtradas) {
                    System.out.printf("  #%d - %s - %s%n", 
                                     orden.getId(), 
                                     orden.getEquipo().getMarca() + " " + orden.getEquipo().getModelo(),
                                     orden.getCliente().getNombreCompleto());
                }
            }
        } catch (Exception e) {
            System.out.println("Error: Selección no válida.");
        }
    }
    
    /**
     * Actualiza el estado de una orden.
     */
    private static void actualizarEstadoOrden() {
        System.out.print("Ingrese el número de orden: ");
        int idOrden = Integer.parseInt(scanner.nextLine());
        
        OrdenReparacion orden = buscarOrdenPorId(idOrden);
        if (orden == null) {
            System.out.println("Error: Orden no encontrada.");
            return;
        }
        
        System.out.println("Orden #" + orden.getId() + " - Estado actual: " + orden.getEstado().getDescripcion());
        
        System.out.println("\nNuevos estados disponibles:");
        for (EstadoOrden estado : EstadoOrden.values()) {
            System.out.println((estado.ordinal() + 1) + ". " + estado.getDescripcion());
        }
        System.out.print("Seleccione nuevo estado: ");
        
        try {
            int sel = Integer.parseInt(scanner.nextLine()) - 1;
            EstadoOrden nuevoEstado = EstadoOrden.values()[sel];
            
            System.out.print("Motivo del cambio: ");
            String motivo = scanner.nextLine().trim();
            
            orden.actualizarEstado(nuevoEstado, motivo);
            System.out.println("✅ Estado actualizado a: " + nuevoEstado.getDescripcion());
            
        } catch (Exception e) {
            System.out.println("Error: Selección no válida.");
        }
    }
    
    /**
     * Registra el diagnóstico de una orden.
     */
    private static void registrarDiagnostico() {
        System.out.print("Ingrese el número de orden: ");
        int idOrden = Integer.parseInt(scanner.nextLine());
        
        OrdenReparacion orden = buscarOrdenPorId(idOrden);
        if (orden == null) {
            System.out.println("Error: Orden no encontrada.");
            return;
        }
        
        System.out.print("Diagnóstico técnico: ");
        String diagnostico = scanner.nextLine().trim();
        
        System.out.print("Tiempo estimado (horas): ");
        double tiempoEstimado = Double.parseDouble(scanner.nextLine());
        
        orden.setDiagnostico(diagnostico, tiempoEstimado);
        System.out.println("✅ Diagnóstico registrado exitosamente.");
    }
    
    /**
     * Asigna un técnico a una orden.
     */
    private static void asignarTecnicoOrden() {
        System.out.print("Ingrese el número de orden: ");
        int idOrden = Integer.parseInt(scanner.nextLine());
        
        OrdenReparacion orden = buscarOrdenPorId(idOrden);
        if (orden == null) {
            System.out.println("Error: Orden no encontrada.");
            return;
        }
        
        System.out.println("\nTécnicos disponibles:");
        for (int i = 0; i < sistema.getTecnicos().size(); i++) {
            Tecnico t = sistema.getTecnicos().get(i);
            System.out.printf("%d. %s - Especialidades: ", i + 1, t.getNombreCompleto());
            t.getEspecialidades().forEach(e -> System.out.print(e.getDescripcion() + " "));
            System.out.println();
        }
        
        System.out.print("Seleccione técnico: ");
        int sel = Integer.parseInt(scanner.nextLine()) - 1;
        
        if (sel >= 0 && sel < sistema.getTecnicos().size()) {
            Tecnico tecnico = sistema.getTecnicos().get(sel);
            orden.asignarTecnico(tecnico);
            System.out.println("✅ Técnico " + tecnico.getNombreCompleto() + " asignado a la orden #" + idOrden);
        } else {
            System.out.println("Error: Selección no válida.");
        }
    }
    
    /**
     * Registra el uso de repuestos en una orden.
     */
    private static void registrarUsoRepuestos() {
        System.out.print("Ingrese el número de orden: ");
        int idOrden = Integer.parseInt(scanner.nextLine());
        
        OrdenReparacion orden = buscarOrdenPorId(idOrden);
        if (orden == null) {
            System.out.println("Error: Orden no encontrada.");
            return;
        }
        
        System.out.println("\nRepuestos disponibles en inventario:");
        for (Repuesto rep : sistema.getRepuestos()) {
            if (rep.getStockActual() > 0) {
                System.out.printf("  %s - %s (Stock: %d, Precio: $%.2f)%n", 
                                 rep.getCodigo(), rep.getNombre(), 
                                 rep.getStockActual(), rep.getPrecioVenta());
            }
        }
        
        System.out.print("\nCódigo del repuesto a usar: ");
        String codigo = scanner.nextLine().trim();
        
        Repuesto repuesto = buscarRepuestoPorCodigo(codigo);
        if (repuesto == null) {
            System.out.println("Error: Repuesto no encontrado.");
            return;
        }
        
        System.out.print("Cantidad a usar: ");
        int cantidad = Integer.parseInt(scanner.nextLine());
        
        if (repuesto.tieneStockSuficiente(cantidad)) {
            orden.usarRepuesto(repuesto, cantidad);
            System.out.println("✅ Repuesto registrado. Stock actualizado.");
        } else {
            System.out.println("⚠️ Stock insuficiente. La orden pasa a estado: Esperando Repuestos");
            orden.usarRepuesto(repuesto, cantidad);
        }
    }
    
    /**
     * Busca una orden por ID (método auxiliar).
     */
    private static OrdenReparacion buscarOrdenPorId(int id) {
        return sistema.getOrdenesReparacion().stream()
            .filter(o -> o.getId() == id)
            .findFirst()
            .orElse(null);
    }
    
    // ============ MÓDULO DE BITÁCORA ============
    
    /**
     * Menú de bitácora (técnico).
     */
    private static void menuBitacora() {
        System.out.print("Ingrese el número de orden para ver/registrar bitácora: ");
        int idOrden = Integer.parseInt(scanner.nextLine());
        
        OrdenReparacion orden = buscarOrdenPorId(idOrden);
        if (orden == null) {
            System.out.println("Error: Orden no encontrada.");
            return;
        }
        
        System.out.println("\n--- BITÁCORA ORDEN #" + idOrden + " ---");
        System.out.println("1. Ver bitácora completa");
        System.out.println("2. Registrar nueva actividad");
        System.out.print("Seleccione: ");
        
        try {
            int opcion = Integer.parseInt(scanner.nextLine());
            
            if (opcion == 1) {
                List<ActividadBitacora> bitacora = orden.getBitacora();
                if (bitacora.isEmpty()) {
                    System.out.println("No hay actividades registradas.");
                } else {
                    for (ActividadBitacora actividad : bitacora) {
                        System.out.println("  " + actividad.toString());
                    }
                }
            } else if (opcion == 2) {
                System.out.print("Descripción de la actividad: ");
                String descripcion = scanner.nextLine().trim();
                System.out.print("Tiempo invertido (horas): ");
                double tiempo = Double.parseDouble(scanner.nextLine());
                
                orden.registrarActividad(descripcion, tiempo);
                System.out.println("✅ Actividad registrada.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Entrada no válida.");
        }
    }
    
    // ============ MÓDULO DE FACTURACIÓN ============
    
    /**
     * Menú de facturación.
     */
    private static void menuFacturacion() {
        System.out.println("\n--- FACTURACIÓN ---");
        System.out.print("Ingrese el número de orden completada: ");
        int idOrden = Integer.parseInt(scanner.nextLine());
        
        OrdenReparacion orden = buscarOrdenPorId(idOrden);
        if (orden == null) {
            System.out.println("Error: Orden no encontrada.");
            return;
        }
        
        if (orden.getEstado() != EstadoOrden.LISTO_PARA_ENTREGAR && 
            orden.getEstado() != EstadoOrden.ENTREGADO) {
            System.out.println("Error: Solo se pueden facturar órdenes listas o entregadas.");
            return;
        }
        
        System.out.println("Orden #" + idOrden);
        System.out.println("Cliente: " + orden.getCliente().getNombreCompleto());
        System.out.println("Costo repuestos: $" + String.format("%.2f", orden.calcularCostoRepuestos()));
        
        System.out.print("Valor mano de obra por hora: $");
        double valorHora = Double.parseDouble(scanner.nextLine());
        
        System.out.print("Horas de mano de obra: ");
        double horas = Double.parseDouble(scanner.nextLine());
        
        System.out.println("\nFormas de pago:");
        for (FormaPago fp : FormaPago.values()) {
            System.out.println((fp.ordinal() + 1) + ". " + fp.getDescripcion());
        }
        System.out.print("Seleccione forma de pago: ");
        int fpSel = Integer.parseInt(scanner.nextLine()) - 1;
        FormaPago formaPago = FormaPago.values()[fpSel];
        
        int idFactura = sistema.getFacturas().size() + 1;
        Factura factura = new Factura(idFactura, LocalDateTime.now(), orden.getCliente(), 
                                      orden.getEquipo(), orden, valorHora, horas, formaPago);
        
        // Agregar repuestos usados
        for (OrdenReparacion.RepuestoUtilizado ru : orden.getRepuestosUtilizados()) {
            factura.agregarRepuesto(ru.getRepuesto(), ru.getCantidad(), ru.getPrecioUnitario());
        }
        
        sistema.getFacturas().add(factura);
        
        System.out.println("\n✅ Factura generada exitosamente:");
        System.out.println("─".repeat(50));
        System.out.println("Factura #" + idFactura);
        System.out.println("Fecha: " + factura.getFecha().format(dateFormatter));
        System.out.println("Cliente: " + factura.getCliente().getNombreCompleto());
        System.out.println("Subtotal: $" + String.format("%.2f", factura.calcularSubtotal()));
        System.out.println("IVA (19%): $" + String.format("%.2f", factura.calcularIVA()));
        System.out.println("TOTAL: $" + String.format("%.2f", factura.calcularTotal()));
        System.out.println("Forma de pago: " + factura.getFormaPago().getDescripcion());
        System.out.println("─".repeat(50));
    }
    
    /**
     * Menú de facturación y reportes (admin).
     */
    private static void menuFacturacionReportes() {
        System.out.println("\n--- FACTURACIÓN Y REPORTES ---");
        System.out.println("1. Generar factura");
        System.out.println("2. Ver todas las facturas");
        System.out.println("3. Reporte de repuestos más usados");
        System.out.println("0. Volver");
        System.out.print("Seleccione: ");
        
        try {
            int opcion = Integer.parseInt(scanner.nextLine());
            if (opcion == 1) {
                menuFacturacion();
            } else if (opcion == 2) {
                consultarFacturas();
            } else if (opcion == 3) {
                reporteRepuestosMasUsados();
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Entrada no válida.");
        }
    }
    
    /**
     * Consulta todas las facturas.
     */
    private static void consultarFacturas() {
        if (sistema.getFacturas().isEmpty()) {
            System.out.println("No hay facturas generadas.");
            return;
        }
        
        for (Factura f : sistema.getFacturas()) {
            System.out.printf("#%d - %s - %s - Total: $%.2f%n", 
                             f.getId(), f.getFecha().format(dateFormatter),
                             f.getCliente().getNombreCompleto(), f.calcularTotal());
        }
    }
    
    /**
     * Reporte de repuestos más utilizados.
     */
    private static void reporteRepuestosMasUsados() {
        System.out.println("\n--- REPUESTOS MÁS UTILIZADOS ---");
        
        Map<Repuesto, Integer> contador = new HashMap<>();
        
        for (OrdenReparacion orden : sistema.getOrdenesReparacion()) {
            for (OrdenReparacion.RepuestoUtilizado ru : orden.getRepuestosUtilizados()) {
                contador.merge(ru.getRepuesto(), ru.getCantidad(), Integer::sum);
            }
        }
        
        if (contador.isEmpty()) {
            System.out.println("No hay datos de uso de repuestos.");
            return;
        }
        
        contador.entrySet().stream()
            .sorted(Map.Entry.<Repuesto, Integer>comparingByValue().reversed())
            .forEach(entry -> System.out.printf("%s - Cantidad usada: %d%n", 
                                               entry.getKey().getNombre(), entry.getValue()));
    }
    
    // ============ MÓDULO DE USUARIOS ============
    
    /**
     * Menú de gestión de usuarios (solo admin).
     */
    private static void menuGestionUsuarios() {
        System.out.println("\n--- GESTIÓN DE USUARIOS ---");
        System.out.println("Usuarios registrados:");
        for (UsuarioSistema u : sistema.getUsuarios()) {
            System.out.printf("  %s - Rol: %s%n", u.getUsername(), u.getRol().getDescripcion());
        }
    }
    
    // ============ MÉTODOS AUXILIARES ============
    
    /**
     * Limita la longitud de un texto para mostrarlo en tablas.
     */
    private static String limitarTexto(String texto, int longitud) {
        if (texto == null) return "";
        return texto.length() > longitud ? texto.substring(0, longitud - 3) + "..." : texto;
    }
}