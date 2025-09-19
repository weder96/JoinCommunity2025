package dev.wsousa;

import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.constructs.Construct;

public class InfrastructureStack extends Stack {
    public InfrastructureStack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public InfrastructureStack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);
        // new CreateBucket(this);
        // new CreateLambdaCron(this);
        // new CreateDynamoDb(this);
        // new CreateSqsAndSns(this);
        // new CreateDynamoMapDb(this);
        // new CreateDynamoMapDb(this);
        new CreateKnowledgeBasesLambdaAPI(this);
    }


}
