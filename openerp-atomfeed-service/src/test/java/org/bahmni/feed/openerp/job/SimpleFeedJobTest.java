package org.bahmni.feed.openerp.job;

import com.sun.syndication.io.FeedException;
import org.bahmni.feed.openerp.client.AtomFeedClientHelper;
import org.ict4h.atomfeed.client.service.AtomFeedClient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.bahmni.feed.openerp.job.Jobs.DRUG_FEED;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SimpleFeedJobTest {

    private SimpleFeedJob simpleFeedJob;

    @Mock
    private AtomFeedClientHelper atomFeedClientHelper;

    @Mock
    private AtomFeedClient atomFeedClient;

    @Before
    public void setUp() throws FeedException {
        MockitoAnnotations.initMocks(this);
        simpleFeedJob = new SimpleFeedJob(atomFeedClientHelper);
        when(atomFeedClientHelper.getAtomFeedClient(DRUG_FEED)).thenReturn(atomFeedClient);
    }

    @Test
    public void shouldRecreateAtomFeedClientOnUnauthorizedResponse() throws FeedException {
        simpleFeedJob.handleAuthorizationException(new RuntimeException("HTTP response code: 401"), DRUG_FEED);

        verify(atomFeedClientHelper).getAtomFeedClient(DRUG_FEED);
    }

    @Test
    public void shouldRecreateAtomFeedClientOnForbiddenResponse() throws FeedException {
        simpleFeedJob.handleAuthorizationException(new RuntimeException("Bad response code of 403"), DRUG_FEED);

        verify(atomFeedClientHelper).getAtomFeedClient(DRUG_FEED);
    }

    @Test
    public void shouldRecreateAtomFeedClientOnRedirectResponse() throws FeedException {
        simpleFeedJob.handleAuthorizationException(new RuntimeException("Unexpected response status 302"), DRUG_FEED);

        verify(atomFeedClientHelper).getAtomFeedClient(DRUG_FEED);
    }


    @Test
    public void shouldRecreateAtomFeedClientWhenProcessFeedFailsWithRedirection() throws FeedException {
        doThrow(new RuntimeException("Unexpected response status 302")).when(atomFeedClient).processEvents();

        simpleFeedJob.processFeed(DRUG_FEED);

        verify(atomFeedClientHelper, times(2)).getAtomFeedClient(DRUG_FEED);
    }

    @Test
    public void shouldRecreateAtomFeedClientWhenProcessFailedEventsFailsWithRedirection() throws FeedException {
        doThrow(new RuntimeException("Unexpected response status 302")).when(atomFeedClient).processFailedEvents();

        simpleFeedJob.processFailedEvents(DRUG_FEED);

        verify(atomFeedClientHelper, times(2)).getAtomFeedClient(DRUG_FEED);
    }
}