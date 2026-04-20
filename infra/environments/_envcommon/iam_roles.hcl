terraform {
  source = "git::https://github.com/catenda/terraform-modules.git//shared/iam_role_eks?ref=main"
}

locals {
  env_vars    = read_terragrunt_config(find_in_parent_folders("env.hcl"))
  region_vars = read_terragrunt_config(find_in_parent_folders("region.hcl"))

  environment      = local.env_vars.locals.environment
  aws_account_id   = local.env_vars.locals.aws_account_id
  aws_region       = local.region_vars.locals.aws_region
  aws_profile      = local.env_vars.locals.aws_profile
  oidc_provider_id = local.env_vars.locals.oidc_provider_id

  secrets_manager_arn = run_cmd(
    "aws", "rds", "describe-db-instances",
    "--db-instance-identifier", "authz-service",
    "--query", "DBInstances[0].MasterUserSecret.SecretArn",
    "--output", "text",
    "--region", local.aws_region,
    "--profile", local.aws_profile
  )
}

inputs = {
  env  = local.environment
  name = "authz-service"

  oidc_providers = {
    main = {
      provider_arn               = "arn:aws:iam::${local.aws_account_id}:oidc-provider/oidc.eks.${local.aws_region}.amazonaws.com/id/${local.oidc_provider_id}"
      namespace_service_accounts = ["default:authz-service"]
    }
  }

  permissions = {
    AllowSecretsManager = {
      actions   = ["secretsmanager:GetSecretValue", "secretsmanager:DescribeSecret"]
      resources = [local.secrets_manager_arn]
    }
  }

  tags = {
    Service = "authz-service"
  }
}
