package com.garethahealy.githubstats.services;

import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;
import org.kohsuke.github.GHRepository;
import org.kohsuke.github.GHRepositoryCloneTraffic;
import org.kohsuke.github.GHRepositoryViewTraffic;

import java.io.IOException;

@ApplicationScoped
public class GitHubTrafficLookupService {

    private final Logger logger;

    public GitHubTrafficLookupService(Logger logger) {
        this.logger = logger;
    }

    public GHRepositoryCloneTraffic getCloneTraffic(GHRepository repo) {
        try {
            return repo.getCloneTraffic();
        } catch (IOException e) {
            logger.warnf("Unable to fetch clone traffic for %s/%s because: %s",
                repo.getOwnerName(), repo.getName(), e.getMessage());
            return null;
        }
    }

    public GHRepositoryViewTraffic getViewTraffic(GHRepository repo) {
        try {
            return repo.getViewTraffic();
        } catch (IOException e) {
            logger.warnf("Unable to fetch view traffic for %s/%s because: %s",
                repo.getOwnerName(), repo.getName(), e.getMessage());
            return null;
        }
    }
}
