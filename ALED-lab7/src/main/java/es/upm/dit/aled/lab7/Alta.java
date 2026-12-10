package es.upm.dit.aled.lab7;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;



/**
 * Servlet implementation class Alta
 */
@WebServlet("/alta")
public class Alta extends HttpServlet {

    @Override
    public void init() {
    	if(getServletContext().getAttribute("repo") == null )
    		getServletContext().setAttribute("repo", new PacienteRepository(getServletContext())); //creación del repositorio vacío
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	// preparo al aordenador para leer el fichero alta.html
		InputStream file = getServletContext().getResourceAsStream("/alta.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
	
	//leo línea a línea el fichero html
		String pagina = "", linea; //todo el código html va a estar en este Stirng que inicialmente lo crea vacío
		while((linea = html.readLine()) != null)
			pagina += linea;
		
	// reenvío del fichero al cliente	
		PrintWriter out = response.getWriter();
		response.setContentType("text/html");
		out.println(pagina); //imprime todo el Stirng página que contiene alta.html
		out.close();
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		// recuperar parámetros
		String nombre=request.getParameter("nombre");
		String apellidos=request.getParameter("apellidos");
		String dni=request.getParameter("dni");
		
		//leer la plantilla HTML, igual que el doGet
		InputStream file=getServletContext().getResourceAsStream("/alta.html");
		InputStreamReader reader1=new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
		String pagina="", linea;
		while ((linea=html.readLine())!= null)
			pagina+=linea;
		
		//Rellenar el mensaje
		PacienteRepository repo=(PacienteRepository) getServletContext().getAttribute("repo"); //creamos el objeto de PacienteRepository
		if(repo.findByDni(dni)!=null)
			pagina=pagina.replace("<h2></h2>","<h2>El paciente con DNI+ dni + ya existe </h2>");
		else {
			Paciente p= new Paciente(nombre,apellidos,dni); //como no existe, me creo al paciente nuevo con los parametros creados al principio
			repo.addPaciente(p);
			pagina=pagina.replace("<h2></h2>","<h2>El paciente se ha dado de alta </h2>");
		}
		
		//Enviar la respuesta
		response.setContentType("text/html"); //tipo de contenido que manda
		PrintWriter out=response.getWriter();
		out.println(pagina);
		out.close();
	}
}
