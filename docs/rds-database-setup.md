# How to Create a New RDS Database (Staging & Production)

To create a new database for this service, you **must create a Pull Request in the `infrastructure` repository**:

👉 [https://github.com/catenda/infrastructure](https://github.com/catenda/infrastructure)

Databases are provisioned automatically with Terragrunt.


## ✅ Prerequisites

Before creating the PR:

* Request a **dedicated KMS key** from the Platform team.
* You cannot create a DB without a valid KMS key ARN.


## 📝 Required Configuration

When adding a new database configuration, the following fields are **mandatory**:

* **identifier** – Unique name of the RDS instance
* **engine** – Database engine (e.g., `postgres`, `mysql`)
* **engine_version** – Exact engine version to use
* **db_name** – Initial database name (required when creating a fresh DB)
* **kms_key_id** – ARN of the dedicated KMS key (mandatory)
* **private_subnets** – Private subnet IDs from the existing VPC
* **vpc_id** – Existing VPC ID (staging or production)
* **rds_security_group_rules** – Rules allowing application access from the existing VPC (and EKS cluster)

You are attaching the database to an **existing network setup**, not creating networking resources, as shown in the following examples.


## 🧱 Default Configuration

Unless explicitly changed, the database will be created with:

* Multi-AZ enabled
* Deletion protection enabled
* Final snapshot required on deletion
* Performance Insights enabled
* IAM DB authentication enabled
* Allocated storage: **20 GiB**
* Max autoscaling storage: **100 GiB**
* Instance class: **db.t3.small**
* Storage type: **gp2**

You do **NOT** need to manage master password manually.
By default, credentials are handled by **RDS-managed secret**.


## 🧪 Staging Example

📍 Path:

```
terragrunt/environments/staging/eu-west-1/rds/authz-service
```

📍 Staging VPC:

```
vpc-0427351fe8fe27fb2
```

### staging/rds/authz-service/terragrunt.hcl

```hcl
include {
  path = find_in_parent_folders("root.hcl")
}

terraform {
  source = "${get_repo_root()}/terragrunt/modules/aws_rds_instance"
}

dependency "vpc" {
  config_path = "../../vpc"
}

inputs = {
  identifier     = "authz-service"
  engine         = "postgres"
  engine_version = "16.12"
  db_name        = "authz-service"

  kms_key_id     = "REPLACE_WITH_KMS_ARN"

  private_subnets = dependency.vpc.outputs.private_subnets
  vpc_id          = dependency.vpc.outputs.vpc_id

  rds_security_group_rules = {
    ingress = [
      {
        from_port   = 5432
        to_port     = 5432
        protocol    = "tcp"
        description = "Allow Postgres traffic from EKS VPC"
        cidr_blocks = [dependency.vpc.outputs.vpc_cidr_block]
      }
    ]
    egress = [
      {
        from_port   = 0
        to_port     = 0
        protocol    = "-1"
        cidr_blocks = ["0.0.0.0/0"]
      }
    ]
  }

  default_tags = {
    Environment = "staging"
    Service     = "authz-service"
  }
}
```


## 🚀 Production Example

📍 Path:

```
terragrunt/environments/prod/eu-west-1/rds/authz-service
```

📍 Production VPC:

```
vpc-1e36267c
```

```hcl
include {
  path = find_in_parent_folders("root.hcl")
}

terraform {
  source = "${get_repo_root()}/terragrunt/modules/aws_rds_instance"
}

dependency "vpc" {
  config_path = "../vpc"
}

dependency "eks_vpc" {
  config_path = "../../eks/vpc"
}

inputs = {
  identifier     = "authz-service"
  engine         = "postgres"
  engine_version = "16.12"
  db_name        = "authz-service"

  kms_key_id     = "REPLACE_WITH_KMS_ARN"

  private_subnets = dependency.vpc.outputs.private_subnets
  vpc_id          = dependency.vpc.outputs.vpc_id

  rds_security_group_rules = {
    ingress = [
      {
        from_port   = 5432
        to_port     = 5432
        protocol    = "tcp"
        description = "Allow Postgres traffic from EKS VPC"
        cidr_blocks = [dependency.eks_vpc.outputs.vpc_cidr_block]
      }
    ]
    egress = [
      {
        from_port   = 0
        to_port     = 0
        protocol    = "-1"
        cidr_blocks = ["0.0.0.0/0"]
      }
    ]
  }

  default_tags = {
    Environment = "prod"
    Service     = "authz-service"
  }
}
```


## 🔧 If You Need More Resources

If your service requires:

### More Storage

```
allocated_storage     = 200
max_allocated_storage = 1000
```

### Larger Instance

```
instance_class = "db.m6g.large"
```

## ⚠ Performance Insights (MySQL Limitation)

For some MySQL configurations (for example certain instance classes or engine versions), **Performance Insights is not supported**.

If you encounter the following error during provisioning:

```
InvalidParameterCombination: Performance Insights not supported for this configuration
```

You must explicitly disable it in your configuration:

```hcl
performance_insights_enabled = false
```


## 🚦 Apply the Database configuration

After your PR is merged:

Use the Terragrunt workflow:

👉 [https://github.com/catenda/infrastructure/actions/workflows/terragrunt.yml](https://github.com/catenda/infrastructure/actions/workflows/terragrunt.yml)

### Select:

* **Environment**: `staging` or `prod`
* **Target directory**: `rds/authz-service`
