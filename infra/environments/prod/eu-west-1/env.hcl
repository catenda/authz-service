locals {
  aws_profile         = "prod"
  s3_backend_bucket   = "catenda-terraform-state-prod"
  dynamodb_table      = "catenda-tf-locks-prod"
  environment         = "prod"
  aws_account_id      = "999251511487"
  oidc_provider_id    = "AA82CD3A31AA9279E794CCC431384082"
}
