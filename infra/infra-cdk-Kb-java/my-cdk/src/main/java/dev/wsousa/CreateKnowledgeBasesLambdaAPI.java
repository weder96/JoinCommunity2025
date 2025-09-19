package dev.wsousa;

import software.amazon.awscdk.Duration;
import software.amazon.awscdk.services.apigateway.*;
import software.amazon.awscdk.services.iam.*;
import software.amazon.awscdk.services.lambda.Code;
import software.amazon.awscdk.services.lambda.Function;
import software.amazon.awscdk.services.lambda.FunctionProps;
import software.amazon.awscdk.services.lambda.Runtime;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class CreateKnowledgeBasesLambdaAPI {
    public CreateKnowledgeBasesLambdaAPI(InfrastructureStack myStack) {
        cdkKnowledgeBasesLambdaAPI(myStack);
    }

    public  void cdkKnowledgeBasesLambdaAPI(InfrastructureStack myStack){
        Role role = createLambdaRole(myStack);

        Function createItemFunction = new Function(myStack, "knowledgeBasesFunction", getLambdaFunctionProps(role,  "knowledgeBasesFunction","py"));
        RestApi api = new RestApi(myStack, "KnowbaseApi", RestApiProps.builder().restApiName("KnowledgeBases Service").build());
        IResource items = api.getRoot().addResource("Knowbase");
        Integration createOneIntegration = new LambdaIntegration(createItemFunction);
        items.addMethod("GET", createOneIntegration);
        addCorsOptions(items);
    }


    private void addCorsOptions(IResource item) {
        List<MethodResponse> methoedResponses = new ArrayList<>();

        Map<String, Boolean> responseParameters = new HashMap<>();
        responseParameters.put("method.response.header.Access-Control-Allow-Headers", Boolean.TRUE);
        responseParameters.put("method.response.header.Access-Control-Allow-Methods", Boolean.TRUE);
        responseParameters.put("method.response.header.Access-Control-Allow-Credentials", Boolean.TRUE);
        responseParameters.put("method.response.header.Access-Control-Allow-Origin", Boolean.TRUE);
        methoedResponses.add(MethodResponse.builder()
                .responseParameters(responseParameters)
                .statusCode("200")
                .build());
        MethodOptions methodOptions = MethodOptions.builder()
                .methodResponses(methoedResponses)
                .build();

        Map<String, String> requestTemplate = new HashMap<>();
        requestTemplate.put("application/json","{\"statusCode\": 200}");
        List<IntegrationResponse> integrationResponses = new ArrayList<>();

        Map<String, String> integrationResponseParameters = new HashMap<>();
        integrationResponseParameters.put("method.response.header.Access-Control-Allow-Headers","'Content-Type,X-Amz-Date,Authorization,X-Api-Key,X-Amz-Security-Token,X-Amz-User-Agent'");
        integrationResponseParameters.put("method.response.header.Access-Control-Allow-Origin","'*'");
        integrationResponseParameters.put("method.response.header.Access-Control-Allow-Credentials","'false'");
        integrationResponseParameters.put("method.response.header.Access-Control-Allow-Methods","'OPTIONS,GET,PUT,POST,DELETE'");
        integrationResponses.add(IntegrationResponse.builder()
                .responseParameters(integrationResponseParameters)
                .statusCode("200")
                .build());
        Integration methodIntegration = MockIntegration.Builder.create()
                .integrationResponses(integrationResponses)
                .passthroughBehavior(PassthroughBehavior.NEVER)
                .requestTemplates(requestTemplate)
                .build();

        item.addMethod("OPTIONS", methodIntegration, methodOptions);
    }


    private FunctionProps getLambdaFunctionProps(Role role, String nameFunction, String extension) {
        try{
            String lambdaContent = readFileAsString("./lambda/".concat(nameFunction).concat(".").concat(extension));
            return  FunctionProps.builder()
                    .description("Lambda ".concat(nameFunction))
                    .code(Code.fromInline(lambdaContent))
                    .handler("index.lambda_handler")
                    .role(role)
                    .memorySize(512)
                    .timeout(Duration.seconds(300))
                    .runtime(Runtime.PYTHON_3_13)
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String readFileAsString(String fileName) throws Exception {
        String data = "";
        try {
            data = new String(Files.readAllBytes(Paths.get(fileName)), "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return data;
    }

    private Function createDbSetupLambdaFunction(InfrastructureStack myStack,
                                                 Role role,
                                                 String nameFunction) {
        try{
            Function function = Function.Builder.create(myStack, nameFunction)
                    .runtime(Runtime.JAVA_21)
                    .memorySize(1024)
                    .timeout(Duration.seconds(29))
                    .code(Code.fromAsset("/home/weder/Documentos/Projects/CampusParty2024/lambda/aws-lambda-consumer/target/aws-lambda-consumer-bedrock-1.0-lambda-package.zip"))
                    .handler("dev.wsousa.StreamLambdaHandler::handleRequest")
                    .environment(new HashMap<String, String>() {{
                        put("SECRET_NAME", "users");
                    }})
                    .build();

            return function;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public Role createLambdaRole(InfrastructureStack myStack){
        PolicyStatement statement2 = PolicyStatement.Builder.create()
                .effect(Effect.ALLOW)
                .actions(Arrays.asList(new String[] {"logs:CreateLogGroup","logs:CreateLogStream","logs:PutLogEvents"}))
                .resources(Arrays.asList(new String[] {"arn:aws:logs:*:*:*"})).build();

        PolicyStatement statement3Lambda = PolicyStatement.Builder.create()
                .effect(Effect.ALLOW)
                .actions(Arrays.asList(new String[] {"bedrock:InvokeModel"}))
                .resources(Arrays.asList(new String[] {"arn:aws:bedrock:*:*:*"})).build();

        PolicyStatement statementQueryToKnowledgeBases = PolicyStatement.Builder.create()
                .effect(Effect.ALLOW)
                .actions(Arrays.asList(new String[] {"bedrock:Retrieve","bedrock:RetrieveAndGenerate"}))
                .resources(Arrays.asList(new String[] {"arn:aws:bedrock:*:*:*"})).build();

        PolicyDocument policyDocument = PolicyDocument.Builder.create()
                .statements(Arrays.asList(new PolicyStatement[]{statement2, statement3Lambda,statementQueryToKnowledgeBases })).build();


        return Role.Builder.create(myStack,"LambdaIAMRole")
                .roleName("LambdaIAMRole")
                .inlinePolicies(Collections.singletonMap("key", policyDocument))
                .path("/")
                .assumedBy(new ServicePrincipal("lambda.amazonaws.com")).build();
    }
}
