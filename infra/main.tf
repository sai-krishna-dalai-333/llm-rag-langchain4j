terraform {
  required_providers {
    render = {
      source  = "render-oss/render"
      version = "~> 1.0"
    }
  }
}

provider "render" {
  api_key = var.render_api_key
}

resource "render_web_service" "gemini_rag_agent" {
  name   = "gemini-rag-agent"
  plan   = "free"
  region = "frankfurt"

  runtime_source = {
    docker = {
      repo_url = "https://github.com/${var.github_repo}"
      branch   = "main"
    }
  }

  env_vars = {
    "GEMINI_API_KEY" = {
      value = var.gemini_api_key
    }
  }
}

output "live_agent_url" {
  value = render_web_service.gemini_rag_agent.url
}