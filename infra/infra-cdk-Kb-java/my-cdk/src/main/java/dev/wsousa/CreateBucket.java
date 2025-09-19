package dev.wsousa;

import software.amazon.awscdk.services.s3.Bucket;
import software.amazon.awscdk.services.s3.BucketEncryption;
import software.amazon.awscdk.services.s3.BucketProps;

public class CreateBucket {
    public CreateBucket(InfrastructureStack myStack) {
        createBucket(myStack);
    }

    private void createBucket(InfrastructureStack myStack) {
        // The code that defines your stack goes here
        Bucket bucket = new Bucket(myStack, "MyBucket", new BucketProps.Builder()
                .versioned(true)
                .encryption(BucketEncryption.KMS_MANAGED)
                .build());
    }
}
