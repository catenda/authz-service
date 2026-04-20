locals {
  aws_profile         = "dev"
  s3_backend_bucket   = "catenda-terraform-state-staging"
  dynamodb_table      = "catenda-tf-locks-staging"
  environment         = "staging"
  aws_account_id      = "529219089249"
  oidc_provider_id    = "F75DC37C20ED83C5475E818EC0871057"
}