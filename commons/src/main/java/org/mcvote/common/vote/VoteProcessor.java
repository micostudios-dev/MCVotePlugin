package org.mcvote.common.vote;

import org.mcvote.api.Vote;

@FunctionalInterface
public interface VoteProcessor {

    VoteProcessResult process(Vote vote, boolean manual);
}
