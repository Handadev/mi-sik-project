package org.mesik.crawling.crawler;

import org.mesik.crawling.domain.CpType;

import java.util.List;

public interface Crawler {

    CpType getCpType();

    List<CrawlResult> crawl();
}
