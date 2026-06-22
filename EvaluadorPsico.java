import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.*;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;
import java.util.Random;

public class EvaluadorPsico extends Agent {
    protected void setup() {
        // 1. Registro en Páginas Amarillas
        ServiceDescription servicio = new ServiceDescription();
        servicio.setType("evaluacion-psicologica");
        servicio.setName(this.getLocalName());
        
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.addServices(servicio);
        try { DFService.register(this, dfd); } 
        catch (FIPAException e) { e.printStackTrace(); }

        System.out.println("Evaluador Psicológico listo y registrado.");

        // 2. Lógica de Negocio: Recibir petición, evaluar y responder
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    System.out.println("Evaluador Psicológico evaluando a: " + msg.getContent());
                    // Lógica propia: Genera nota aleatoria entre 50 y 100
                    int nota = new Random().nextInt(51) + 50; 
                    
                    ACLMessage reply = msg.createReply();
                    reply.setContent(String.valueOf(nota));
                    myAgent.send(reply);
                } else {
                    block();
                }
            }
        });
    }
}