locals {
  profile     = read_terragrunt_config(find_in_parent_folders("profile.hcl"))
  env_vars    = read_terragrunt_config(find_in_parent_folders("env.hcl"))
  region_vars = read_terragrunt_config(find_in_parent_folders("region.hcl"))

  s3_bucket   = local.env_vars.locals.s3_backend_bucket
  dynamodb    = local.env_vars.locals.dynamodb_table
  aws_region  = local.region_vars.locals.aws_region
  aws_profile = local.env_vars.locals.aws_profile
}

generate "provider" {
  path      = "provider.tf"
  if_exists = "overwrite_terragrunt"
  contents  = <<EOF
provider "aws" {
  region  = "${local.aws_region}"
  profile = "${local.aws_profile}"
  default_tags {
    tags = {
      ManagedBy   = "Terraform"
      Environment = "${local.env_vars.locals.environment}"
    }
  }
}
EOF
}

remote_state {
  backend = "s3"
  config = {
    bucket         = local.s3_bucket
    key            = "authz-service/${path_relative_to_include()}/terraform.tfstate"
    region         = local.aws_region
    encrypt        = true
    dynamodb_table = local.dynamodb
    profile        = local.aws_profile
  }

  generate = {
    path      = "backend.tf"
    if_exists = "overwrite_terragrunt"
  }
}

inputs = {
  env = local.env_vars.locals.environment
}
