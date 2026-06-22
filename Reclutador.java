import jade.core.Agent;
import jade.core.behaviours.*;
import jade.core.AID;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.*;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;

public class Reclutador extends Agent {
    private int respuestasRecibidas = 0;
    private int notaTecnica = 0;
    private int notaPsicologica = 0;

    protected void setup() {
        System.out.println("Reclutador iniciando proceso de contratación...");
        String candidato = "Juan Perez";

        // 1. Buscar evaluadores en Páginas Amarillas y enviar solicitud
        buscarYEnviar("evaluacion-tecnica", candidato);
        buscarYEnviar("evaluacion-psicologica", candidato);

        // 2. Escuchar respuestas y aplicar lógica colaborativa
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    int nota = Integer.parseInt(msg.getContent());
                    respuestasRecibidas++;

                    if (msg.getSender().getLocalName().contains("Tecnico")) {
                        notaTecnica = nota;
                    } else {
                        notaPsicologica = nota;
                    }

                    // Lógica de negocio final colaborativa (lee a los otros agentes)
                    if (respuestasRecibidas == 2) {
                        System.out.println("\n--- RESULTADO COLABORATIVO ---");
                        System.out.println("Nota Técnica leída: " + notaTecnica);
                        System.out.println("Nota Psicológica leída: " + notaPsicologica);
                        
                        double promedio = (notaTecnica + notaPsicologica) / 2.0;
                        System.out.println("Promedio Final: " + promedio);

                        if (promedio >= 70) {
                            System.out.println("DECISIÓN RRHH: ¡Candidato CONTRATADO!");
                        } else {
                            System.out.println("DECISIÓN RRHH: Candidato Rechazado.");
                        }
                        // Termina el agente
                        myAgent.doDelete(); 
                    }
                } else {
                    block();
                }
            }
        });
    }

    private void buscarYEnviar(String tipoServicio, String candidato) {
        DFAgentDescription dfd = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType(tipoServicio);
        dfd.addServices(sd);

        try {
            DFAgentDescription[] resultado = DFService.search(this, dfd);
            if (resultado.length > 0) {
                ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
                msg.addReceiver(resultado[0].getName());
                msg.setContent(candidato);
                send(msg);
            }
        } catch (FIPAException e) {
            e.printStackTrace();
        }
    }
}