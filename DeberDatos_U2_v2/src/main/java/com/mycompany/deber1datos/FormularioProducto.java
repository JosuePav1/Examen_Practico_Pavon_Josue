/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.deber1datos;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class FormularioProducto extends JFrame {
    
    private JTextField txtNombre;
    private JTextField txtPrecio;
    private JTextField txtStock;
    private JTextField txtBuscar; 
    
    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnNuevo; 
    private JButton btnSeleccionarImagen; 
    private JButton btnAlertaStock;
    private JButton btnProbarConsultas; 
    
    private JComboBox<String> cbProductos;
    private JButton btnEditar;
    private JButton btnEliminar;
    
    private JLabel lblImagen; 
    private byte[] imagenBytes = null; 
    
    private List<Producto> listaProductos; 
    private int idProductoEdicion = -1; 
    
    private static SessionFactory factory; 

    public FormularioProducto() {
        setTitle("TESQUIMSA - CRUD con ORM");
        setSize(450, 650); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        if (factory == null) {
            factory = getFactory();
        }

        // ✅ Insertamos clientes y facturas de prueba la primera vez
        insertarDatosDePrueba();

        // --- CAMPOS DE TEXTO ---
        JLabel lblNombre = new JLabel("Nombre:");
        lblNombre.setBounds(30, 20, 100, 25);
        add(lblNombre);

        txtNombre = new JTextField();
        txtNombre.setBounds(130, 20, 200, 25);
        add(txtNombre);

        JLabel lblPrecio = new JLabel("Precio:");
        lblPrecio.setBounds(30, 60, 100, 25);
        add(lblPrecio);

        txtPrecio = new JTextField();
        txtPrecio.setBounds(130, 60, 200, 25);
        add(txtPrecio);

        JLabel lblStock = new JLabel("Stock:");
        lblStock.setBounds(30, 100, 100, 25);
        add(lblStock);

        txtStock = new JTextField();
        txtStock.setBounds(130, 100, 200, 25);
        add(txtStock);

        // --- SECCIÓN DE IMAGEN ---
        lblImagen = new JLabel("Sin Imagen", SwingConstants.CENTER);
        lblImagen.setBounds(130, 140, 100, 100);
        lblImagen.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        add(lblImagen);

        btnSeleccionarImagen = new JButton("Subir Imagen...");
        btnSeleccionarImagen.setBounds(240, 180, 90, 25);
        add(btnSeleccionarImagen);

        // --- BOTONES CREAR / ACTUALIZAR / LIMPIAR ---
        btnGuardar = new JButton("Guardar (Crear)");
        btnGuardar.setBounds(30, 260, 140, 30);
        add(btnGuardar);
        
        btnActualizar = new JButton("Actualizar");
        btnActualizar.setBounds(180, 260, 140, 30);
        btnActualizar.setEnabled(false); 
        add(btnActualizar);

        btnNuevo = new JButton("Nuevo / Limpiar Cajas");
        btnNuevo.setBounds(30, 300, 290, 25);
        add(btnNuevo);

        // --- CAJITA DE FILTRO ---
        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setBounds(30, 350, 100, 25);
        add(lblBuscar);

        txtBuscar = new JTextField();
        txtBuscar.setBounds(130, 350, 200, 25);
        add(txtBuscar);

        // --- SECCIÓN LEER / ELIMINAR / EDITAR ---
        JLabel lblEliminar = new JLabel("Lista (Leer):");
        lblEliminar.setBounds(30, 390, 100, 25);
        add(lblEliminar);

        cbProductos = new JComboBox<>();
        cbProductos.setBounds(130, 390, 200, 25);
        add(cbProductos);

        btnEditar = new JButton("Editar");
        btnEditar.setBounds(30, 430, 140, 30);
        add(btnEditar);

        btnEliminar = new JButton("Eliminar");
        btnEliminar.setBounds(180, 430, 140, 30);
        add(btnEliminar);

        // --- BOTÓN DE ALERTA DE STOCK ---
        btnAlertaStock = new JButton("⚠️ Revisar Stock Bajo");
        btnAlertaStock.setBounds(30, 480, 290, 30); 
        btnAlertaStock.setBackground(new Color(255, 204, 204)); 
        add(btnAlertaStock);

        // --- BOTÓN PARA PROBAR JPQL ---
        btnProbarConsultas = new JButton("🔍 Probar Consultas JPQL Extra");
        btnProbarConsultas.setBounds(30, 520, 290, 30);
        btnProbarConsultas.setBackground(new Color(204, 229, 255)); 
        add(btnProbarConsultas);

        // --- ACCIONES BOTONES ---
        btnGuardar.addActionListener(e -> crearProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnEditar.addActionListener(e -> prepararEdicion());
        btnActualizar.addActionListener(e -> actualizarProducto());
        btnNuevo.addActionListener(e -> limpiarCajas()); 
        btnSeleccionarImagen.addActionListener(e -> seleccionarImagen());
        btnAlertaStock.addActionListener(e -> revisarStockBajo());
        btnProbarConsultas.addActionListener(e -> probarConsultasJPQL()); 

        // --- FILTRO ---
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrar(); }
            
            private void filtrar() {
                cargarProductosEnCombo(txtBuscar.getText().trim());
            }
        });

        cargarProductosEnCombo(""); 
    }

    private SessionFactory getFactory() {
        Configuration config = new Configuration();
        config.setProperty("hibernate.connection.driver_class", "org.sqlite.JDBC");
        config.setProperty("hibernate.connection.url", "jdbc:sqlite:tesquimsa.db");
        config.setProperty("hibernate.dialect", "org.hibernate.community.dialect.SQLiteDialect");
        config.setProperty("hibernate.show_sql", "false");
        config.setProperty("hibernate.hbm2ddl.auto", "update");
        
        return config.addAnnotatedClass(Producto.class)
                     .addAnnotatedClass(Categoria.class)
                     .addAnnotatedClass(Cliente.class)
                     .addAnnotatedClass(Factura.class)
                     .addAnnotatedClass(DetalleFactura.class)
                     .buildSessionFactory();
    }

    
    private void insertarDatosDePrueba() {
        try (Session session = factory.openSession()) {
            // Verificamos si ya hay clientes para no duplicarlos
            Long count = session.createQuery("SELECT count(c) FROM Cliente c", Long.class).uniqueResult();
            if (count == 0) {
                Transaction tx = session.beginTransaction();

                // 1. Crear Clientes
                Cliente c1 = new Cliente();
                c1.setNombre("Juan Perez");
                c1.setDni("1753134160");
                c1.setCorreo("juan@mail.com");
                session.persist(c1);

                Cliente c2 = new Cliente();
                c2.setNombre("Maria Lopez");
                c2.setDni("0987654321");
                c2.setCorreo("maria@mail.com");
                session.persist(c2);

              
                Factura f1 = new Factura();
                f1.setFecha("2026-12-01");
                f1.setTotal(150.50);
                f1.setCliente(c1);
                session.persist(f1);

                Factura f2 = new Factura();
                f2.setFecha("2026-12-02");
                f2.setTotal(300.00);
                f2.setCliente(c1);
                session.persist(f2);

                Factura f3 = new Factura();
                f3.setFecha("2026-11-15");
                f3.setTotal(50.00);
                f3.setCliente(c2);
                session.persist(f3);

                tx.commit();
                System.out.println("✅ Datos de prueba insertados correctamente.");
            }
        } catch (Exception e) {
            System.out.println("Error al insertar datos de prueba: " + e.getMessage());
        }
    }

    private void seleccionarImagen() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imágenes", "jpg", "jpeg", "png"));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();
            try {
                imagenBytes = Files.readAllBytes(archivo.toPath());
                ImageIcon icon = new ImageIcon(imagenBytes);
                Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                lblImagen.setIcon(new ImageIcon(img));
                lblImagen.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al leer la imagen.");
            }
        }
    }

    private void crearProducto() {
        try {
            String nombre = txtNombre.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim().replace(",", "."));
            int stock = Integer.parseInt(txtStock.getText().trim());

            if(nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre no puede estar vacío.");
                return;
            }

            try (Session session = factory.openSession()) {
                Transaction tx = session.beginTransaction();
                Producto nuevo = new Producto(nombre, precio, stock);
                nuevo.setImagen(imagenBytes);
                session.persist(nuevo);
                tx.commit();
                JOptionPane.showMessageDialog(this, "✅ ¡Producto Creado!");
                limpiarCajas();
                cargarProductosEnCombo(""); 
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: En Precio y Stock solo debes escribir números.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error inesperado: " + ex.getMessage());
        }
    }

    private void cargarProductosEnCombo(String filtroNombre) {
        cbProductos.removeAllItems(); 
        try (Session session = factory.openSession()) {
            String hql = "from Producto";
            if (filtroNombre != null && !filtroNombre.isEmpty()) {
                hql += " where lower(nombre) like :filtro";
            }
            
            var query = session.createQuery(hql, Producto.class);
            if (filtroNombre != null && !filtroNombre.isEmpty()) {
                query.setParameter("filtro", "%" + filtroNombre.toLowerCase() + "%");
            }
            
            listaProductos = query.list();
            for (Producto p : listaProductos) {
                cbProductos.addItem("ID " + p.getId() + " - " + p.getNombre() + " ($" + p.getPrecio() + ")");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar lista: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void prepararEdicion() {
        int index = cbProductos.getSelectedIndex();
        if (index == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto de la lista primero.");
            return;
        }
        Producto p = listaProductos.get(index);
        txtNombre.setText(p.getNombre());
        txtPrecio.setText(String.valueOf(p.getPrecio()));
        txtStock.setText(String.valueOf(p.getStock()));
        
        imagenBytes = p.getImagen();
        if (imagenBytes != null && imagenBytes.length > 0) {
            ImageIcon icon = new ImageIcon(imagenBytes);
            Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            lblImagen.setIcon(new ImageIcon(img));
            lblImagen.setText("");
        } else {
            lblImagen.setIcon(null);
            lblImagen.setText("Sin Imagen");
        }
        
        idProductoEdicion = p.getId().intValue(); 
        btnGuardar.setEnabled(false); 
        btnActualizar.setEnabled(true); 
    }

    private void actualizarProducto() {
        try {
            String nombre = txtNombre.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim().replace(",", "."));
            int stock = Integer.parseInt(txtStock.getText().trim());

            try (Session session = factory.openSession()) {
                Transaction tx = session.beginTransaction();
                Producto p = session.get(Producto.class, (long) idProductoEdicion);
                if (p != null) {
                    p.setNombre(nombre);
                    p.setPrecio(precio); 
                    p.setStock(stock);   
                    p.setImagen(imagenBytes); 
                    session.merge(p); 
                    tx.commit();
                    JOptionPane.showMessageDialog(this, "🔄 ¡Producto Actualizado!");
                    limpiarCajas();
                    cargarProductosEnCombo(txtBuscar.getText().trim());
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: Revisa que el Precio y el Stock sean números válidos.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar: " + ex.getMessage());
        }
    }

    private void eliminarProducto() {
        int index = cbProductos.getSelectedIndex();
        if (index == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto de la lista.");
            return;
        }
        Producto productoABorrar = listaProductos.get(index);

        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            Producto p = session.get(Producto.class, productoABorrar.getId());
            if (p != null) {
                session.remove(p);
                tx.commit();
                JOptionPane.showMessageDialog(this, "🗑️ ¡Producto Eliminado!");
                limpiarCajas();
                cargarProductosEnCombo(txtBuscar.getText().trim()); 
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar: " + e.getMessage());
        }
    }

    private void limpiarCajas() {
        txtNombre.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        txtBuscar.setText(""); 
        imagenBytes = null;    
        lblImagen.setIcon(null);
        lblImagen.setText("Sin Imagen");
        idProductoEdicion = -1;
        btnGuardar.setEnabled(true);    
        btnActualizar.setEnabled(false); 
        cbProductos.setSelectedIndex(-1); 
    }
    
    private void revisarStockBajo() {
        List<Producto> productosBajos = obtenerProductosBajosStock(10);
        
        if (productosBajos.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "✅ Todo en orden. No hay productos con stock menor o igual a 10.", 
                "Inventario Saludable", JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder mensaje = new StringBuilder("⚠️ ¡ALERTA DE INVENTARIO!\n\n");
            mensaje.append("Los siguientes productos necesitan ser recargados:\n\n");
            for (Producto p : productosBajos) {
                mensaje.append("🔴 ").append(p.getNombre())
                       .append(" (Quedan solo: ").append(p.getStock()).append(")\n");
            }
            JOptionPane.showMessageDialog(this, mensaje.toString(), 
                "Alerta de Reabastecimiento", JOptionPane.WARNING_MESSAGE);
        }
    }

   
    private void probarConsultasJPQL() {
        try {
           
            String dniPrueba = JOptionPane.showInputDialog(this, 
                "Ingresa el DNI del cliente para buscar sus facturas:\n" +
                "(Prueba con: 1712345678 o 0987654321)", 
                "Consulta JPQL", JOptionPane.QUESTION_MESSAGE);

        
            if (dniPrueba == null || dniPrueba.trim().isEmpty()) {
                return;
            }

    
            List<Cliente> clientes = obtenerClientesPaginados(1, 5);
            
            
            List<Factura> facturas = obtenerFacturasPorCliente(dniPrueba.trim());

            String mensaje = "✅ DEMOSTRACIÓN DE CONSULTAS JPQL:\n\n" +
                             "1. Paginación (Clientes Pág 1):\n" +
                             "   -> Se encontraron " + clientes.size() + " clientes.\n\n" +
                             "2. Facturas por DNI (" + dniPrueba.trim() + "):\n" +
                             "   -> Se encontraron " + facturas.size() + " facturas.\n\n" +
                             "(Revisa la consola de NetBeans para ver el detalle)";

            JOptionPane.showMessageDialog(this, mensaje, "Resultados JPQL", JOptionPane.INFORMATION_MESSAGE);

            // Imprimimos en consola
            System.out.println("--- CONSULTA 1: PAGINACIÓN ---");
            for (Cliente c : clientes) {
                System.out.println("Cliente: " + c.getNombre() + " - DNI: " + c.getDni());
            }
            
            System.out.println("--- CONSULTA 2: FACTURAS POR CLIENTE (" + dniPrueba + ") ---");
            if (facturas.isEmpty()) {
                System.out.println("No se encontraron facturas para este DNI.");
            } else {
                for (Factura f : facturas) {
                    System.out.println("Factura ID: " + f.getId() + " - Fecha: " + f.getFecha() + " - Total: " + f.getTotal());
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al probar consultas: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public List<Producto> obtenerProductosBajosStock(int limiteStock) {
        try (Session session = factory.openSession()) {
            String jpql = "SELECT p FROM Producto p WHERE p.stock <= :limite ORDER BY p.precio ASC";
            return session.createQuery(jpql, Producto.class)
                          .setParameter("limite", limiteStock)
                          .list();
        }
    }

    public List<Cliente> obtenerClientesPaginados(int pagina, int tamaño) {
        try (Session session = factory.openSession()) {
            String jpql = "SELECT c FROM Cliente c ORDER BY c.nombre ASC";
            return session.createQuery(jpql, Cliente.class)
                          .setFirstResult((pagina - 1) * tamaño)
                          .setMaxResults(tamaño)
                          .list();
        }
    }

    public List<Factura> obtenerFacturasPorCliente(String dniCliente) {
        try (Session session = factory.openSession()) {
            String jpql = "SELECT f FROM Factura f WHERE f.cliente.dni = :dni ORDER BY f.fecha DESC";
            return session.createQuery(jpql, Factura.class)
                          .setParameter("dni", dniCliente)
                          .list();
        }
    }
}