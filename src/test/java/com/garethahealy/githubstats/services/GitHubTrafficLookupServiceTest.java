package com.garethahealy.githubstats.services;

import org.jboss.logging.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kohsuke.github.GHFileNotFoundException;
import org.kohsuke.github.GHRepository;
import org.kohsuke.github.GHRepositoryCloneTraffic;
import org.kohsuke.github.GHRepositoryViewTraffic;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GitHubTrafficLookupServiceTest {

    private final Logger logger = Logger.getLogger(GitHubTrafficLookupServiceTest.class);

    @Mock
    GHRepository repo;

    private GitHubTrafficLookupService service;

    @BeforeEach
    void setUp() {
        service = new GitHubTrafficLookupService(logger);
        lenient().when(repo.getOwnerName()).thenReturn("redhat-cop");
        lenient().when(repo.getName()).thenReturn("vault-config-operator-ghsa-99p2-gffr-q8rj");
    }

    @Test
    void getCloneTraffic_returnsTraffic_whenApiSucceeds() throws Exception {
        GHRepositoryCloneTraffic traffic = mock(GHRepositoryCloneTraffic.class);
        when(repo.getCloneTraffic()).thenReturn(traffic);

        assertSame(traffic, service.getCloneTraffic(repo));
    }

    @Test
    void getCloneTraffic_returnsNull_whenApiReturnsNotFound() throws Exception {
        when(repo.getCloneTraffic()).thenThrow(new GHFileNotFoundException("https://api.github.com/repos/.../traffic/clones"));

        assertNull(service.getCloneTraffic(repo));
    }

    @Test
    void getViewTraffic_returnsTraffic_whenApiSucceeds() throws Exception {
        GHRepositoryViewTraffic traffic = mock(GHRepositoryViewTraffic.class);
        when(repo.getViewTraffic()).thenReturn(traffic);

        assertSame(traffic, service.getViewTraffic(repo));
    }

    @Test
    void getViewTraffic_returnsNull_whenApiReturnsNotFound() throws Exception {
        when(repo.getViewTraffic()).thenThrow(new GHFileNotFoundException("https://api.github.com/repos/.../traffic/views"));

        assertNull(service.getViewTraffic(repo));
    }
}
