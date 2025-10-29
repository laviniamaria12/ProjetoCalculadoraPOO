import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.text.NumberFormat;
import java.util.Locale;


interface ICalculo {
    
    String getNome();

    
    void executar(Scanner scanner);
}


abstract class CalculoBase implements ICalculo {
    
    protected double resultado;
    
    
    protected static final Locale brLocale = new Locale("pt", "BR");
    protected static final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(brLocale);
    protected static final NumberFormat numberFormat = NumberFormat.getNumberInstance(brLocale);

    
    @Override
    public final void executar(Scanner scanner) {
        System.out.println("\n--- " + getNome() + " ---");
        try {
            coletarEntradas(scanner);
            calcular();
            exibirResultado();
        } catch (Exception e) {
            System.err.println("Ocorreu um erro durante o cálculo: " + e.getMessage());
           
            if (scanner.hasNextLine()) {
                 scanner.nextLine();
            }
        }
        System.out.println("---------------------------------\n");
    }

    
    protected abstract void coletarEntradas(Scanner scanner);

    
    protected abstract void calcular();

    
    protected abstract void exibirResultado();
    
}

class CalculoSalarioLiquido extends CalculoBase {
    private double salarioBruto;
    private double descontos;
    private double beneficios;

    @Override
    public String getNome() {
        return "Cálculo de Salário Líquido";
    }

    @Override
    protected void coletarEntradas(Scanner scanner) {
        System.out.print("Digite o salário bruto (R$): ");
        this.salarioBruto = scanner.nextDouble();
        System.out.print("Digite o total de descontos (INSS, IRRF, etc.) (R$): ");
        this.descontos = scanner.nextDouble();
        System.out.print("Digite o total de benefícios (VR, VA, etc.) (R$): ");
        this.beneficios = scanner.nextDouble();
    }

    @Override
    protected void calcular() {
        this.resultado = this.salarioBruto - this.descontos + this.beneficios;
    }

    @Override
    protected void exibirResultado() {
        System.out.println("O seu salário líquido é: " + currencyFormat.format(this.resultado));
    }
}


class CalculoIMC extends CalculoBase {
    private double peso;
    private double altura;

    @Override
    public String getNome() {
        return "Cálculo de IMC (Índice de Massa Corporal)";
    }

    @Override
    protected void coletarEntradas(Scanner scanner) {
        System.out.print("Digite seu peso (em kg, ex: 70.5): ");
        this.peso = scanner.nextDouble();
        System.out.print("Digite sua altura (em metros, ex: 1.75): ");
        this.altura = scanner.nextDouble();
    }

    @Override
    protected void calcular() {
        if (this.altura <= 0) {
            throw new ArithmeticException("Altura não pode ser zero ou negativa.");
        }
        this.resultado = this.peso / (this.altura * this.altura);
    }

    @Override
    protected void exibirResultado() {
        System.out.printf("Seu IMC é: %.2f%n", this.resultado);
        
        String classificacao;
        if (this.resultado < 18.5) {
            classificacao = "Abaixo do peso";
        } else if (this.resultado < 24.9) {
            classificacao = "Peso normal";
        } else if (this.resultado < 29.9) {
            classificacao = "Sobrepeso";
        } else if (this.resultado < 34.9) {
            classificacao = "Obesidade Grau I";
        } else if (this.resultado < 39.9) {
            classificacao = "Obesidade Grau II";
        } else {
            classificacao = "Obesidade Grau III";
        }
        System.out.println("Classificação: " + classificacao);
    }
}


class CalculoConversaoMoeda extends CalculoBase {
    private double valorOriginal;
    private double cotacao;
    private String nomeMoedaDestino;

    @Override
    public String getNome() {
        return "Conversão de Moedas (Real para outra)";
    }

    @Override
    protected void coletarEntradas(Scanner scanner) {
        System.out.print("Digite o valor em Reais (BRL) que deseja converter: ");
        this.valorOriginal = scanner.nextDouble();
        scanner.nextLine(); // Consumir nova linha
        
        System.out.print("Digite o nome da moeda de destino (ex: Dólar, Euro): ");
        this.nomeMoedaDestino = scanner.nextLine();
        
        System.out.print("Digite a cotação atual (quantos Reais vale 1 unidade da moeda destino): ");
        this.cotacao = scanner.nextDouble();
    }

    @Override
    protected void calcular() {
         if (this.cotacao <= 0) {
            throw new ArithmeticException("Cotação deve ser maior que zero.");
        }
        
        this.resultado = this.valorOriginal / this.cotacao;
    }

    @Override
    protected void exibirResultado() {
        String valorBRL = currencyFormat.format(this.valorOriginal);
        
        String valorConvertido = numberFormat.format(this.resultado); 

        System.out.printf("%s equivalem a aproximadamente %s (%s) na cotação de %s.%n",
            valorBRL, valorConvertido, this.nomeMoedaDestino, numberFormat.format(this.cotacao));
    }
}


class CalculoJurosSimples extends CalculoBase {
    private double capital;
    private double taxa;
    private int tempo;

    @Override
    public String getNome() {
        return "Cálculo de Juros Simples";
    }

    @Override
    protected void coletarEntradas(Scanner scanner) {
        System.out.print("Digite o capital inicial (R$): ");
        this.capital = scanner.nextDouble();
        System.out.print("Digite a taxa de juros (em %, ex: 5 para 5%): ");
        this.taxa = scanner.nextDouble() / 100.0; // Converte para decimal
        System.out.print("Digite o tempo (em meses): ");
        this.tempo = scanner.nextInt();
    }

    @Override
    protected void calcular() {
        double juros = this.capital * this.taxa * this.tempo;
        this.resultado = this.capital + juros; 
    }

    @Override
    protected void exibirResultado() {
        System.out.println("O montante final após " + this.tempo + " meses será de: " + currencyFormat.format(this.resultado));
    }
}


class CalculoJurosCompostos extends CalculoBase {
    private double capital;
    private double taxa;
    private int tempo;

    @Override
    public String getNome() {
        return "Cálculo de Juros Compostos";
    }

    @Override
    protected void coletarEntradas(Scanner scanner) {
        System.out.print("Digite o capital inicial (R$): ");
        this.capital = scanner.nextDouble();
        System.out.print("Digite a taxa de juros (em %, ex: 5 para 5% ao mês): ");
        this.taxa = scanner.nextDouble() / 100.0; 
        System.out.print("Digite o tempo (em meses): ");
        this.tempo = scanner.nextInt();
    }

    @Override
    protected void calcular() {
        // M = C * (1 + i)^t
        this.resultado = this.capital * Math.pow(1 + this.taxa, this.tempo);
    }

    @Override
    protected void exibirResultado() {
        System.out.println("O montante final após " + this.tempo + " meses será de: " + currencyFormat.format(this.resultado));
    }
}


class CalculoConsumoEnergia extends CalculoBase {
    private double consumoKwh;
    private double custoPorKwh;

    @Override
    public String getNome() {
        return "Cálculo de Consumo de Energia Elétrica";
    }

    @Override
    protected void coletarEntradas(Scanner scanner) {
        System.out.print("Digite o consumo em kWh no mês: ");
        this.consumoKwh = scanner.nextDouble();
        System.out.print("Digite o custo por kWh (em R$, ex: 0.85): ");
        this.custoPorKwh = scanner.nextDouble();
    }

    @Override
    protected void calcular() {
        this.resultado = this.consumoKwh * this.custoPorKwh;
    }

    @Override
    protected void exibirResultado() {
        System.out.println("O custo total da energia elétrica será de: " + currencyFormat.format(this.resultado));
    }
}



public class Aplicacao {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        
        List<ICalculo> calculosDisponiveis = new ArrayList<>();
        
        
        calculosDisponiveis.add(new CalculoSalarioLiquido());
        calculosDisponiveis.add(new CalculoIMC());
        calculosDisponiveis.add(new CalculoConversaoMoeda());
        calculosDisponiveis.add(new CalculoJurosSimples());
        calculosDisponiveis.add(new CalculoJurosCompostos());
        calculosDisponiveis.add(new CalculoConsumoEnergia());

        
        Aplicacao app = new Aplicacao();

        while (true) {
            app.exibirMenu(calculosDisponiveis);
            
            try {
                int escolha = scanner.nextInt();
                
                if (escolha == 0) {
                    System.out.println("Encerrando programa...");
                    break;
                }
                
                
                if (escolha > 0 && escolha <= calculosDisponiveis.size()) {
                    
                    ICalculo calculoSelecionado = calculosDisponiveis.get(escolha - 1);
                    
                    
                    calculoSelecionado.executar(scanner);
                    
                } else {
                    System.out.println("Opção inválida. Tente novamente.");
                }
            } catch (java.util.InputMismatchException e) {
                System.err.println("Entrada inválida. Por favor, digite um número.");
                scanner.next(); 
            }
        }
        
        scanner.close();
    }

    
    private void exibirMenu(List<ICalculo> calculos) {
        System.out.println("===== CALCULADORA POLIMÓRFICA =====");
        System.out.println("Escolha uma das opções abaixo:");
        
        
        for (int i = 0; i < calculos.size(); i++) {
            
            System.out.printf("%d. %s%n", (i + 1), calculos.get(i).getNome());
        }
        
        System.out.println("0. Sair");
        System.out.print("Sua opção: ");
    }
}