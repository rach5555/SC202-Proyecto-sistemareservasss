import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.JPanel;
import javax.swing.JLabel;
import java.awt.GridLayout;
import java.awt.Font;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

public class Principal {
    static Empleado[] empleados = new Empleado[100];
    static Espacio[] espacios = new Espacio[200];
    static Reserva[] reservas = new Reserva[1000];
    static int[][] s1 = new int[4][5], s2 = new int[5][5], s3 = new int[6][5];
    static int totalEspacios = 0, totalReservas = 0;
    static String historial = "";

    static void mostrar(String texto) {
        JTextArea area = new JTextArea(texto, 22, 48);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JOptionPane.showMessageDialog(null, new JScrollPane(area));
    }
    static void mensaje(String texto) { JOptionPane.showMessageDialog(null, texto); }
    static String pedir(String texto) { return JOptionPane.showInputDialog(null, texto); }
    static int numero(String texto) {
        while (true) {
            String dato = pedir(texto);
            if (dato == null) return -1;
            try { return Integer.parseInt(dato); }
            catch (NumberFormatException e) { mensaje("Ingrese un numero entero."); }
        }
    }
    static void registrar(String texto) { historial += texto + "\n"; }
    static int agregar(String nombre, String clase, int capacidad, int turnos) {
        if (totalEspacios == espacios.length) return -1;
        espacios[totalEspacios] = new Espacio(nombre, clase, capacidad, turnos);
        return totalEspacios++;
    }
    static void cargarPiso(int[][] piso, String nombre) {
        for (int f = 0; f < piso.length; f++) {
            for (int c = 0; c < 5; c++) {
                int i = agregar(nombre + " " + (char)('A'+f) + (c+1), "Parqueo", 1, 1);
                piso[f][c] = i;
                if (f == piso.length-1 && c < 3) espacios[i].tipo = 'E';
                else if (f == 0 && (c == 0 || c == 4)) espacios[i].tipo = 'D';
            }
        }
    }
    static void iniciar() {
        empleados[0] = new Empleado(1,"Ana Mora",true,false);
        empleados[1] = new Empleado(2,"Luis Rojas",false,false);
        empleados[2] = new Empleado(3,"Maria Solis",false,true);
        empleados[3] = new Empleado(4,"Carlos Vega",false,false);
        empleados[4] = new Empleado(5,"Sofia Castro",false,false);
        cargarPiso(s1,"S1"); cargarPiso(s2,"S2"); cargarPiso(s3,"S3");
        for (int i=1;i<=4;i++) agregar("Sala "+i,"Sala",i*5,1);
        for (int i=1;i<=3;i++) agregar("Cubiculo "+i,"Cubiculo",1,9);
        agregar("Auditorio","Auditorio",50,2);
        agregar("Mesa 1","Ping-pong",1,18); agregar("Mesa 1","Billar",1,18);
        agregar("Cancha 1","Futbol",12,1); agregar("Cancha 2","Futbol",12,1);
        agregar("Cancha 1","Baloncesto",10,1);
        agregar("Cancha 1","Tenis",2,1); agregar("Cancha 2","Tenis",2,1);
    }
    static int buscarEmpleado(int id) {
        for (int i=0;i<empleados.length;i++) if (empleados[i]!=null && empleados[i].id==id) return i;
        return -1;
    }
    static String nombre(int id) {
        int i=buscarEmpleado(id); return i==-1 ? "Empleado eliminado" : empleados[i].nombre;
    }
    static int ocupados(int espacio,int turno,int ignorar) {
        int n=0;
        for(int i=0;i<totalReservas;i++) {
            Reserva r=reservas[i];
            if(i!=ignorar && r.activa && r.espacio==espacio && r.turno==turno) n+=r.cantidad;
        }
        return n;
    }
    static boolean ocupado(int espacio) {
        for(int t=0;t<espacios[espacio].turnos;t++) if(ocupados(espacio,t,-1)>0) return true;
        return false;
    }
    static String mapa(int[][] piso,String titulo) {
        String texto=titulo+"\n    1 | 2 | 3 | 4 | 5\n";
        for(int f=0;f<piso.length;f++) {
            texto+=(char)('A'+f)+" | ";
            for(int c=0;c<5;c++) {
                int i=piso[f][c];
                char letra=espacios[i].tipo;
                if(!espacios[i].activo) letra='X';
                else if(ocupado(i)) letra='P';
                texto+=letra+" | ";
            }
            texto+="\n";
        }
        return texto;
    }
    static void verParqueo() {
        String[] niveles = {"S1", "S2", "S3"};
        String nivel = (String) JOptionPane.showInputDialog(null, "Seleccione nivel", "Parqueos",
                JOptionPane.PLAIN_MESSAGE, null, niveles, niveles[0]);
        if (nivel == null) return;
        int[][] piso = s1;
        if (nivel.equals("S2")) piso = s2;
        if (nivel.equals("S3")) piso = s3;
        mostrar(mapa(piso, nivel) + "\nO Libre | P Ocupado | D Director | E Discapacidad | X Inactivo");
    }
    static String clase() {
        int n=numero("1 Parqueo\n2 Sala\n3 Cubiculo\n4 Auditorio\n5 Ping-pong\n6 Billar\n7 Futbol\n8 Baloncesto\n9 Tenis");
        String[] clases={"Parqueo","Sala","Cubiculo","Auditorio","Ping-pong","Billar","Futbol","Baloncesto","Tenis"};
        return n>=1 && n<=9 ? clases[n-1] : "";
    }
    static String catalogo(String clase,boolean todos) {
        String s="";
        for(int i=0;i<totalEspacios;i++) {
            Espacio e=espacios[i];
            if(e.clase.equals(clase)&&(todos||e.activo)) s+=(i+1)+". "+e.nombre+" - capacidad "+e.capacidad+(e.activo?"":" (inactivo)")+"\n";
        }
        return s;
    }
    static int elegir(String clase,boolean todos) {
        String lista=catalogo(clase,todos);
        if(lista.isEmpty()) { mensaje("No hay espacios."); return -1; }
        mostrar(lista);
        int i=numero("Numero de espacio:")-1;
        if(i<0||i>=totalEspacios||!espacios[i].clase.equals(clase)||(!todos&&!espacios[i].activo)) return -1;
        return i;
    }
    static String detalle(Reserva r) {
        Espacio e=espacios[r.espacio];
        return (r.activa ? nombre(r.empleado) : r.nombreEmpleado)+" | "+e.clase+" "+e.nombre+" | "+e.horario(r.turno)+" | Cantidad: "+r.cantidad;
    }
    static String listaReservas(boolean todas) {
        String s="";
        for(int i=0;i<totalReservas;i++) if(todas||reservas[i].activa)
            s+=(i+1)+". "+detalle(reservas[i])+(reservas[i].activa?" (Activa)":" (Liberada)")+"\n";
        return s.isEmpty()?"No hay reservas":s;
    }
    static int elegirReserva() {
        mostrar(listaReservas(false)); int i=numero("Numero de reserva:")-1;
        return i>=0&&i<totalReservas&&reservas[i].activa?i:-1;
    }
    static void reservar(int modificar) {
        String[] clases = {"Parqueo", "Sala", "Cubiculo", "Auditorio", "Ping-pong", "Billar", "Futbol", "Baloncesto", "Tenis"};
        String clase = (String) JOptionPane.showInputDialog(null, "Tipo de espacio:", "Reserva",
                JOptionPane.PLAIN_MESSAGE, null, clases, clases[0]);
        if (clase == null) return;
        if (clase.equals("Parqueo") && modificar < 0) { asignarParqueo(); return; }
        JComboBox<String> lista = new JComboBox<String>();
        int[] indices = new int[totalEspacios];
        int n = 0;
        for (int j = 0; j < totalEspacios; j++) {
            Espacio e = espacios[j];
            if (e.activo && e.clase.equals(clase)) {
                lista.addItem(e.nombre + " - capacidad " + e.capacidad);
                indices[n] = j;
                n++;
            }
        }
        if (n == 0) { mensaje("No hay espacios."); return; }
        Object[] seleccion = {"Seleccione espacio:", lista};
        if (JOptionPane.showConfirmDialog(null, seleccion, "Espacio", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        int i = indices[lista.getSelectedIndex()];
        Espacio e = espacios[i];
        JComboBox<String> personas = new JComboBox<String>();
        int[] ids = new int[empleados.length];
        int k = 0;
        for (int j = 0; j < empleados.length; j++) {
            if (empleados[j] != null) {
                personas.addItem(empleados[j].id + " - " + empleados[j].nombre);
                ids[k] = empleados[j].id;
                k++;
            }
        }
        if (k == 0) { mensaje("No hay empleados."); return; }
        JComboBox<String> turnos = new JComboBox<String>();
        for (int t = 0; t < e.turnos; t++) {
            turnos.addItem(e.horario(t) + " - Libres: " + (e.capacidad - ocupados(i,t,modificar)));
        }
        JTextField cantidadCampo = new JTextField("1");
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Espacio:")); panel.add(new JLabel(e.nombre));
        panel.add(new JLabel("Empleado:")); panel.add(personas);
        panel.add(new JLabel("Horario:")); panel.add(turnos);
        panel.add(new JLabel("Cantidad:")); panel.add(cantidadCampo);
        if (JOptionPane.showConfirmDialog(null, panel, "Datos de reserva", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        int id = ids[personas.getSelectedIndex()];
        int emp = buscarEmpleado(id);
        int t = turnos.getSelectedIndex();
        int cantidad;
        try { cantidad = Integer.parseInt(cantidadCampo.getText()); }
        catch (NumberFormatException ex) { mensaje("Cantidad invalida."); return; }
        if (clase.equals("Parqueo") && ((e.tipo == 'D' && !empleados[emp].director) || (e.tipo == 'E' && !empleados[emp].discapacidad))) {
            mensaje("Campo exclusivo."); return;
        }
        if (cantidad < 1 || cantidad > e.capacidad - ocupados(i,t,modificar)) {
            mensaje("No hay suficientes espacios."); return;
        }
        Reserva nueva = new Reserva(id,i,t,cantidad);
        nueva.nombreEmpleado = empleados[emp].nombre;
        if (modificar >= 0) {
            registrar("Modificada: " + detalle(reservas[modificar]) + " -> " + detalle(nueva));
            reservas[modificar] = nueva;
        } else {
            if (totalReservas == reservas.length) { mensaje("Limite de registros."); return; }
            reservas[totalReservas++] = nueva;
            registrar("Creada: " + detalle(nueva));
        }
        mensaje("Reserva guardada.");
    }
    // Asigna n campos libres de un nivel, respetando los campos exclusivos.
    static void asignarParqueo() {
        String[] niveles = {"S1", "S2", "S3"};
        String nivel = (String) JOptionPane.showInputDialog(null, "Nivel:", "Parqueo",
                JOptionPane.PLAIN_MESSAGE, null, niveles, niveles[0]);
        if (nivel == null) return;
        int[][] piso = s1;
        if (nivel.equals("S2")) piso = s2;
        if (nivel.equals("S3")) piso = s3;
        JComboBox<String> personas = new JComboBox<String>();
        int[] ids = new int[empleados.length];
        int k = 0;
        for (int j = 0; j < empleados.length; j++) {
            if (empleados[j] != null) {
                ids[k++] = empleados[j].id;
                personas.addItem(empleados[j].id + " - " + empleados[j].nombre);
            }
        }
        if (k == 0) { mensaje("No hay empleados."); return; }
        JTextField campo = new JTextField("1");
        Object[] datos = {mapa(piso, nivel), "Empleado:", personas, "Cantidad:", campo};
        if (JOptionPane.showConfirmDialog(null, datos, "Asignar parqueos", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        int n;
        try { n = Integer.parseInt(campo.getText().trim()); }
        catch (NumberFormatException ex) { mensaje("Cantidad invalida."); return; }
        if (n < 1 || n > totalEspacios || n > reservas.length - totalReservas) { mensaje("Cantidad invalida o limite de reservas."); return; }
        int id = ids[personas.getSelectedIndex()];
        Empleado emp = empleados[buscarEmpleado(id)];
        int[] libres = new int[piso.length * 5];
        int total = 0;
        for (int f = 0; f < piso.length; f++) {
            for (int c = 0; c < 5; c++) {
                int i = piso[f][c];
                Espacio e = espacios[i];
                if (e.activo && !ocupado(i) && (e.tipo != 'D' || emp.director)
                        && (e.tipo != 'E' || emp.discapacidad)) libres[total++] = i;
            }
        }
        if (n > total) { mensaje("Solo hay " + total + " campos disponibles para este empleado."); return; }
        String texto = "Campos asignados:\n";
        for (int j = 0; j < n; j++) {
            Reserva r = new Reserva(id, libres[j], 0, 1);
            r.nombreEmpleado = emp.nombre;
            reservas[totalReservas++] = r;
            registrar("Creada: " + detalle(r));
            texto += espacios[libres[j]].nombre + "\n";
        }
        mostrar(texto);
    }
    static boolean nombreRepetido(String clase, String nombre, int ignorar) {
        for (int i = 0; i < totalEspacios; i++) {
            if (i != ignorar && espacios[i].clase.equals(clase)
                    && espacios[i].nombre.equalsIgnoreCase(nombre.trim())) return true;
        }
        return false;
    }
    static void liberar() {
        int i=elegirReserva(); if(i<0)return;
        Reserva r=reservas[i]; int n=r.cantidad==1?1:numero("Cantidad a liberar (maximo "+r.cantidad+"):");
        if(n<1||n>r.cantidad)return;
        registrar("Liberados "+n+": "+detalle(r));
        if(n==r.cantidad){r.nombreEmpleado=nombre(r.empleado);r.activa=false;} else r.cantidad-=n;
        mensaje("Espacios liberados.");
    }
    static void disponibilidad() {
        String s=mapa(s1,"S1")+"\n"+mapa(s2,"S2")+"\n"+mapa(s3,"S3")+"\n";
        for(int i=0;i<totalEspacios;i++) {
            Espacio e=espacios[i]; if(!e.activo||e.clase.equals("Parqueo"))continue;
            s+="\n"+e.clase+" "+e.nombre+"\n";
            for(int t=0;t<e.turnos;t++) {
                s+=e.horario(t)+" | "; int n=ocupados(i,t,-1);
                for(int c=0;c<e.capacidad;c++)s+=c<n?"P ":"O ";
                s+=" ("+(e.capacidad-n)+" libres)\n";
            }
        }
        mostrar(s+"\nRESERVAS ACTIVAS\n"+listaReservas(false));
    }
    static void menuEmpleados() {
        int op=numero("1 Agregar\n2 Consultar\n3 Modificar\n4 Eliminar");
        if(op==2){String s="";for(Empleado e:empleados)if(e!=null)s+=e.id+" - "+e.nombre+" | Director: "+e.director+" | Discapacidad: "+e.discapacidad+"\n";mostrar(s);return;}
        if(op<1||op>4)return;
        int id=numero("ID:"), i=buscarEmpleado(id); if(id<=0)return;
        if(op==1){if(i>=0){mensaje("ID repetido.");return;}for(int j=0;j<empleados.length;j++)if(empleados[j]==null){i=j;break;}}
        if(i<0){mensaje("Registro no disponible.");return;}
        if(op==4){for(int j=0;j<totalReservas;j++)if(reservas[j].activa&&reservas[j].empleado==id){mensaje("Libere las reservas primero.");return;}registrar("Empleado eliminado: "+nombre(id));empleados[i]=null;return;}
        String n=pedir("Nombre:");if(n==null||n.trim().isEmpty())return;
        int d=numero("Director: 1 Si, 0 No"), a=numero("Discapacidad: 1 Si, 0 No");if(d<0||d>1||a<0||a>1)return;
        for(int j=0;j<totalReservas;j++)if(reservas[j].activa&&reservas[j].empleado==id){char tipo=espacios[reservas[j].espacio].tipo;if((tipo=='D'&&d==0)||(tipo=='E'&&a==0)){mensaje("Libere el parqueo exclusivo primero.");return;}}
        empleados[i]=new Empleado(id,n,d==1,a==1);registrar("Empleado guardado: "+n);
    }
    static int capacidad(String clase) {
        if(clase.equals("Sala")){int n=numero("Capacidad: 5, 10, 15 o 20");return n==5||n==10||n==15||n==20?n:-1;}
        if(clase.equals("Auditorio"))return 50;
        if(clase.equals("Futbol"))return 12;
        if(clase.equals("Baloncesto"))return 10;
        if(clase.equals("Tenis"))return 2;
        return 1;
    }
    static void menuEspacios() {
        String clase=clase();if(clase.isEmpty())return;
        int op=numero("1 Agregar o reactivar\n2 Consultar\n3 Modificar\n4 Eliminar o desactivar");
        if(op==2){mostrar(catalogo(clase,true));return;}
        if(op<1||op>4)return;
        boolean fijo=clase.equals("Parqueo")||clase.equals("Auditorio")||clase.equals("Futbol")||clase.equals("Baloncesto")||clase.equals("Tenis");
        if(op==1&&!fijo){String n=pedir("Nombre del espacio:");if(n==null||n.trim().isEmpty())return;if(nombreRepetido(clase,n,-1)){mensaje("Nombre repetido.");return;}int cap=capacidad(clase);if(cap<1)return;int t=clase.equals("Cubiculo")?9:clase.equals("Sala")?1:18;if(agregar(n,clase,cap,t)<0){mensaje("Limite de espacios.");return;}registrar("Espacio agregado: "+clase+" "+n);return;}
        int i=elegir(clase,true);if(i<0)return;Espacio e=espacios[i];
        if(op==1){e.activo=true;registrar("Reactivado: "+e.nombre);return;}
        if(ocupado(i)){mensaje("Libere las reservas primero.");return;}
        if(op==4){if(fijo&&!clase.equals("Parqueo")){mensaje("Este espacio es obligatorio.");return;}if(clase.equals("Parqueo")&&e.tipo=='E'){mensaje("Deben mantenerse tres campos accesibles por piso.");return;}e.activo=false;registrar("Desactivado: "+e.nombre);return;}
        if(clase.equals("Parqueo")){
            if(e.tipo=='E'){mensaje("Campo accesible fijo.");return;}
            int tipo=numero("1 Ordinario\n2 Director");if(tipo!=1&&tipo!=2)return;
            e.tipo=tipo==1?'O':'D';registrar("Tipo de parqueo modificado: "+e.nombre);return;
        }
        String n=pedir("Nuevo nombre:");if(n==null||n.trim().isEmpty())return;
        if(nombreRepetido(clase,n,i)){mensaje("Nombre repetido.");return;}int cap=capacidad(clase);if(cap<1)return;e.nombre=n.trim();e.capacidad=cap;registrar("Espacio modificado: "+n);
    }
    public static void main(String[] args) {
        iniciar(); int op;
        do {
            op=numero("SISTEMA DE RESERVAS\n1 Ver parqueos\n2 Crear reserva\n3 Liberar espacios\n4 Modificar reserva\n5 Consultar disponibilidad\n6 Listar reservas\n7 Catalogo de empleados\n8 Catalogo y distribucion de espacios\n9 Historial\n0 Salir");
            switch(op){case 1:verParqueo();break;case 2:reservar(-1);break;case 3:liberar();break;case 4:int i=elegirReserva();if(i>=0)reservar(i);break;case 5:disponibilidad();break;case 6:mostrar(listaReservas(true));break;case 7:menuEmpleados();break;case 8:menuEspacios();break;case 9:mostrar(historial);break;case 0:case -1:break;default:mensaje("Opcion invalida.");}
        } while(op!=0&&op!=-1);
    }
}
