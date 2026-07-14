package com.mps.common.bo.impl;

import static com.mps.common.Constants.NEW_LINE;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.mps.common.bo.ICitationBO;
import com.mps.common.model.Author;
import com.mps.common.model.CitationDTO;
import com.mps.common.model.Contributor;
import com.mps.common.webapp.util.ScholarStorUtilities;

@Service("citationBO")
public class CitationBOImpl implements ICitationBO {
	private CitationDTO citationDTO;

	@Override
	public String generateArticleCitation(CitationDTO citationDTO, String format) {
		String myCitation = null;
		this.citationDTO = citationDTO;
		switch (format) {
			case "APA":
				myCitation = getArticleAPA();
				break;
			case "MLA":
				myCitation = getArticleMLA();
				break;
			case "CHICAGO":
				myCitation = getArticleChicago();
				break;
			case "EndNote RIS":
				myCitation = getArticleEndNoteRis();
				break;
			case "BibTeX":
				myCitation = getArticleBibTex();
				break;
			case "EndNote Generic":
				myCitation = getArticleEndNoteGeneric();
				break;
			case "Plain Text":
				myCitation = getArticlePlainText();
				break;
			case "Medline":
				myCitation = getArticleMedline();
				break;
			case "RefWorks":
				myCitation = getArticleRefworks();
				break;
			default:
				myCitation = getArticlePlainText();
		}
		return myCitation;
	}

	@Override
	public String generateChapterCitation(CitationDTO citationDTO, String format) {
		String myCitation = null;
		this.citationDTO = citationDTO;
		switch (format) {
			case "RIS":
				myCitation = getChapterEndNoteRis();
				break;
			case "BIB":
				myCitation = getChapterBibTex();
				break;
			case "TXT":
				myCitation = getChapterPlainText();
				break;
			default:
				myCitation = getChapterPlainText();
		}
		return myCitation;
	}

	public String getArticleAPA() {
		StringBuilder apa = new StringBuilder();
		int i = 0;
		int count = 0;
		int secondLast = 0;
		count = 0;

		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			secondLast = citationDTO.getArtifactAuthor().size() - 1;
			String[] firstNameArray = null;
			apa.append(NEW_LINE);
			apa.append(NEW_LINE);

			for (Author author : citationDTO.getArtifactAuthor()) {
				if (count > 0) {
					apa.append(", ");
				}
				if (secondLast == 0 && citationDTO.getArtifactAuthor().size() != 1) {
					apa.append(" &" + " ");
				}
				apa.append(author.getLname() + ",");

				if (!StringUtils.isBlank(author.getFname())) {
					firstNameArray = ScholarStorUtilities.getTokensList(author.getFname(), " ");
					i = 0;
					while (i < firstNameArray.length) {
						apa.append(firstNameArray[i].substring(0, 1) + ".");
						i++;
					}
				}
				count++;
				secondLast--;
			}
		}
		apa.append("(" + citationDTO.getPublicationYear() + ").");
		apa.append(citationDTO.getArtifactTitle() + ".");
		apa.append("<i>" + citationDTO.getTitle() + "</i>" + "," + " ");
		apa.append("<i>" + citationDTO.getVolume() + "</i>");
		if (!StringUtils.isEmpty(citationDTO.getIssueNumber())) {
			apa.append("(" + citationDTO.getIssueNumber() + ")");
		}
		apa.append("," + " " + citationDTO.getFirstPage() + "-" + citationDTO.getLastPage() + ".");
		apa.append("doi:" + citationDTO.getArtifactDoi() + ".");
		return apa.toString();

	}

	public String getArticleMLA() {
		StringBuilder mla = new StringBuilder();
		int count = 0;
		int secondLast = 0;
		count = 0;
		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			secondLast = citationDTO.getArtifactAuthor().size() - 1;
			mla.append(NEW_LINE);
			mla.append(NEW_LINE);
			for (Author author : citationDTO.getArtifactAuthor()) {
				if (count > 0) {
					mla.append(", ");
				}
				if (secondLast == 0 && citationDTO.getArtifactAuthor().size() != 1) {
					mla.append(" and" + " ");
				}
				if (count == 0) {
					if (!StringUtils.isBlank(author.getFname())) {
						mla.append(author.getLname() + "," + author.getFname() + ".");
					} else {
						mla.append(author.getLname() + ".");
					}
				} else {
					if (!StringUtils.isBlank(author.getFname())) {
						mla.append(author.getFname() + " " + author.getLname());
					} else {
						mla.append(author.getLname());
					}
				}
				count++;
				secondLast--;
			}
		}
		mla.append('"' + citationDTO.getArtifactTitle() + '"');
		mla.append("<i>" + citationDTO.getTitle() + "</i>" + " ");
		mla.append(citationDTO.getVolume() + ".");
		if (!StringUtils.isEmpty(citationDTO.getIssueNumber())) {
			mla.append("no." + citationDTO.getIssueNumber());
		}
		mla.append("(" + citationDTO.getPublicationYear() + "):");
		mla.append(citationDTO.getFirstPage() + "-" + citationDTO.getLastPage());
		mla.append("doi:" + citationDTO.getArtifactDoi() + ".");

		return mla.toString();
	}

	public String getArticleChicago() {
		StringBuilder chicago = new StringBuilder();
		int count = 0;
		int secondLast = 0;
		count = 0;
		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			secondLast = citationDTO.getArtifactAuthor().size() - 1;
			chicago.append(NEW_LINE);
			chicago.append(NEW_LINE);
			for (Author author : citationDTO.getArtifactAuthor()) {
				if (count > 0) {
					chicago.append(", ");
				}
				if (secondLast == 0 && citationDTO.getArtifactAuthor().size() != 1) {
					chicago.append(" and" + " ");
				}
				if (count == 0) {
					if (!StringUtils.isBlank(author.getFname())) {
						chicago.append(author.getLname() + "," + author.getFname() + ".");
					} else {
						chicago.append(author.getLname() + ".");
					}
				} else {
					if (!StringUtils.isBlank(author.getFname())) {
						chicago.append(author.getLname() + " " + author.getFname());
					} else {
						chicago.append(author.getLname());
					}
				}
				count++;
				secondLast--;
			}
		}
		chicago.append('"' + citationDTO.getArtifactTitle() + '"');
		chicago.append("<i>" + citationDTO.getTitle() + "</i>" + " ");
		chicago.append(citationDTO.getVolume() + ",");
		if (!StringUtils.isEmpty(citationDTO.getIssueNumber())) {
			chicago.append("no." + citationDTO.getIssueNumber());
		}
		chicago.append("(" + citationDTO.getPublicationYear() + "):");
		chicago.append(citationDTO.getFirstPage() + "-" + citationDTO.getLastPage());
		chicago.append("doi:" + citationDTO.getArtifactDoi() + ".");

		return chicago.toString();
	}

	public String getArticleEndNoteRis() {
		StringBuilder ris = new StringBuilder();

		ris.append(NEW_LINE);
		ris.append(NEW_LINE);
		ris.append(NEW_LINE);
		ris.append("TY " + "JOUR");
		ris.append(NEW_LINE);
		ris.append("T1 " + citationDTO.getArtifactTitle());
		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			for (Author author : citationDTO.getArtifactAuthor()) {
				ris.append(NEW_LINE);
				if (!StringUtils.isBlank(author.getFname())) {
					ris.append("AU " + author.getFname() + " " + author.getLname());
				} else {
					ris.append("AU " + " " + author.getLname());
				}
			}
		}
		ris.append(NEW_LINE);
		ris.append("PB " + citationDTO.getPublisherName());
		ris.append(NEW_LINE);
		ris.append("PY " + citationDTO.getPublicationDate());
		ris.append(NEW_LINE);
		ris.append("JO " + citationDTO.getTitle());
		ris.append(NEW_LINE);
		ris.append("VL " + citationDTO.getVolume());
		ris.append(NEW_LINE);
		if (!StringUtils.isEmpty(citationDTO.getIssueNumber())) {
			ris.append("IS " + citationDTO.getIssueNumber());
			ris.append(NEW_LINE);
		}
		ris.append("SP " + citationDTO.getFirstPage());
		ris.append(NEW_LINE);
		ris.append("EP " + citationDTO.getLastPage());
		ris.append(NEW_LINE);
		ris.append("ER");
		ris.append(NEW_LINE);
		return ris.toString();
	}

	public String getArticlePlainText() {
		StringBuilder plainText = new StringBuilder();

		plainText.append(NEW_LINE);
		plainText.append(NEW_LINE);
		plainText.append(NEW_LINE);

		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			int authorSize=citationDTO.getArtifactAuthor().size();
			int counter=0;
			for (Author author : citationDTO.getArtifactAuthor()) {
				if (!StringUtils.isBlank(author.getFname())) {
					if(!StringUtils.isBlank(author.getMname())) {
						plainText.append(author.getLname()+ " " + author.getFname().toUpperCase().charAt(0) + " " + author.getMname().toUpperCase().charAt(0));
					}else {
						int index=author.getFname().indexOf(" ");
						if(index < 0) {
						plainText.append(author.getLname()+ " " + author.getFname().toUpperCase().charAt(0));
							}else {
							plainText.append(author.getLname()+ " " + author.getFname().toUpperCase().charAt(0)+ "" + author.getFname().toUpperCase().charAt(index+1));
							}
					}
					//plainText.append(author.getFname() + " " + author.getLname());
				} else {
					plainText.append(author.getLname());
				}
				counter++;
				if(authorSize>1 && authorSize!=counter) {
				plainText.append(", ");
				}else {
				plainText.append(".");
			}
		}
			
		}

		plainText.append(NEW_LINE);
		plainText.append(citationDTO.getArtifactTitle().trim());
		plainText.append(". ");
		//	plainText.append(NEW_LINE);
		//	plainText.append(citationDTO.getArtifactDoi());

		//	plainText.append(NEW_LINE);
		//	plainText.append(citationDTO.getPublisherName());
		plainText.append(NEW_LINE);
		/*plainText.append(citationDTO.getTitle());*/
		
		if(citationDTO.getJournalShortName()!= null) {
			plainText.append(citationDTO.getJournalShortName());
		}else {
			plainText.append("");
		}
		plainText.append(NEW_LINE);
		plainText.append("" + citationDTO.getPublicationYear() + ";");
		plainText.append(NEW_LINE);
		plainText.append("" + citationDTO.getVolume());
		plainText.append(NEW_LINE);
		if (!StringUtils.isEmpty(citationDTO.getIssueNumber())) {
			plainText.append("(" + citationDTO.getIssueNumber() + ")");
			//		plainText.append(NEW_LINE);
		}
		//JAYPEE-1547  Instead of page number use DOI for the article for Journal JMEDS.
		if(citationDTO.getJournalShortName().equals("J Med Sci")) {
			plainText.append(":");
			plainText.append("" + citationDTO.getArtifactDoi());
			plainText.append(".");
		}else {
       //Start JAYP-61
		if(citationDTO.getFirstPage()!= null || citationDTO.getLastPage()!= null ||(citationDTO.getFirstPage()!= "0" && citationDTO.getLastPage()!="0")) {
			/*
			 * String Fpage=citationDTO.getFirstPage(); int firstPage =
			 * Integer.parseInt(Fpage); String Lpage=citationDTO.getLastPage(); int lastPage
			 * = Integer.parseInt(Lpage);
			 * 
			 * 
			 * if(firstPage>0 && lastPage>0) { plainText.append(":"); plainText.append("" +
			 * citationDTO.getFirstPage() + "-"); plainText.append("" +
			 * citationDTO.getLastPage()); }
			 */
		
		String Fpage = citationDTO.getFirstPage();
		String Lpage = citationDTO.getLastPage();

		boolean isFpageNumeric = Fpage != null && Fpage.matches("\\d+");
		boolean isLpageNumeric = Lpage != null && Lpage.matches("\\d+");

		if ((isFpageNumeric || Fpage != null) && (isLpageNumeric || Lpage != null)) {
		    plainText.append(":");

		    if (isFpageNumeric && isLpageNumeric) {
		        int firstPage = Integer.parseInt(Fpage);
		        int lastPage = Integer.parseInt(Lpage);
		        if (firstPage > 0 && lastPage > 0) {
		            plainText.append(firstPage).append("-").append(lastPage);
		        }
		    } else {
		        plainText.append(Fpage).append("-").append(Lpage);
		    }
		}

		}
		plainText.append(".");	
		}
	//End JAYP-61
		return plainText.toString();
	}

	public String getArticleBibTex() {
		StringBuilder bibtex = new StringBuilder();

		bibtex.append(NEW_LINE);
		bibtex.append(NEW_LINE);
		bibtex.append(NEW_LINE);
		bibtex.append("@ article{");
		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			bibtex.append(citationDTO.getArtifactAuthor().get(0).getLname() + ":" + citationDTO.getFirstPage() + ",");
			bibtex.append(NEW_LINE);
			bibtex.append("author= " + "{");
			for (Author author : citationDTO.getArtifactAuthor()) {
				if (!StringUtils.isBlank(author.getFname())) {
					bibtex.append(author.getFname() + " " + author.getLname() + " " + "and" + " ");
				} else {
					bibtex.append(author.getLname() + " " + "and" + " ");
				}
			}
			bibtex.append("},");
		}
		bibtex.append(NEW_LINE);
		bibtex.append("collaboration= {},");
		bibtex.append(NEW_LINE);
		bibtex.append("title= " + "{" + citationDTO.getArtifactTitle() + "},");
		bibtex.append(NEW_LINE);
		bibtex.append("publisher= " + "{" + citationDTO.getPublisherName() + "},");
		bibtex.append(NEW_LINE);
		bibtex.append("year= " + "{" + citationDTO.getPublicationYear() + "},");
		bibtex.append(NEW_LINE);
		bibtex.append("journal= " + "{" + citationDTO.getTitle() + "},");
		bibtex.append(NEW_LINE);
		bibtex.append("volume= " + "{" + citationDTO.getVolume() + "},");
		bibtex.append(NEW_LINE);
		if (!StringUtils.isEmpty(citationDTO.getIssueNumber())) {
			bibtex.append("number= " + "{" + citationDTO.getIssueNumber() + "},");
			bibtex.append(NEW_LINE);
		}
		bibtex.append("pages= " + "{" + citationDTO.getFirstPage() + "-" + citationDTO.getLastPage() + "},");
		bibtex.append(NEW_LINE);
		bibtex.append("doi= " + "{" + citationDTO.getArtifactDoi() + "}");
		bibtex.append(NEW_LINE);
		bibtex.append("}");
		bibtex.append(NEW_LINE);
		return bibtex.toString();
	}

	public String getArticleEndNoteGeneric() {
		StringBuilder generic = new StringBuilder();

		generic.append(NEW_LINE);
		generic.append(NEW_LINE);
		generic.append(NEW_LINE);
		generic.append("%O " + "Journal Article");
		generic.append(NEW_LINE);
		generic.append("%T " + citationDTO.getArtifactTitle());
		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			for (Author author : citationDTO.getArtifactAuthor()) {
				generic.append(NEW_LINE);
				if (!StringUtils.isBlank(author.getFname())) {
					generic.append("%A " + author.getFname() + " " + author.getLname());
				} else {
					generic.append("%A " + author.getLname());
				}
			}
		}
		generic.append(NEW_LINE);
		generic.append("%I " + citationDTO.getPublisherName());
		generic.append(NEW_LINE);
		generic.append("%D " + "");
		generic.append(NEW_LINE);
		generic.append("%J " + citationDTO.getTitle());
		generic.append(NEW_LINE);
		generic.append("%V " + citationDTO.getVolume());
		generic.append(NEW_LINE);
		if (!StringUtils.isEmpty(citationDTO.getIssueNumber())) {
			generic.append("%N " + citationDTO.getIssueNumber());
			generic.append(NEW_LINE);
		}
		generic.append("%P " + citationDTO.getFirstPage() + "-" + citationDTO.getLastPage());
		generic.append(NEW_LINE);
		generic.append("%U " + citationDTO.getLastPage());
		generic.append(NEW_LINE);
		return generic.toString();
	}

	public String getArticleMedline() {
		StringBuilder medline = new StringBuilder();

		medline.append(NEW_LINE);
		medline.append(NEW_LINE);
		medline.append(NEW_LINE);
		medline.append("PT " + "Journal Article");
		medline.append(NEW_LINE);
		medline.append("TI " + citationDTO.getArtifactTitle());
		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			for (Author author : citationDTO.getArtifactAuthor()) {
				medline.append(NEW_LINE);
				if (!StringUtils.isBlank(author.getFname())) {
					medline.append("FAU " + author.getFname() + " " + author.getLname());
					medline.append(NEW_LINE);
					medline.append("AU " + author.getFname() + " " + author.getLname().charAt(0));
				} else {
					medline.append("FAU " + author.getLname());
					medline.append(NEW_LINE);
					medline.append("AU " + author.getLname().charAt(0));
				}
			}
		}
		medline.append(NEW_LINE);
		medline.append("DP " + "");
		medline.append(NEW_LINE);
		medline.append("JT " + citationDTO.getTitle());
		medline.append(NEW_LINE);
		medline.append("VI " + citationDTO.getVolume());
		medline.append(NEW_LINE);
		if (!StringUtils.isEmpty(citationDTO.getIssueNumber())) {
			medline.append("IP " + citationDTO.getIssueNumber());
			medline.append(NEW_LINE);
		}
		medline.append("PG " + citationDTO.getFirstPage() + "-" + citationDTO.getLastPage());
		medline.append(NEW_LINE);
		medline.append("AID " + citationDTO.getArtifactDoi());
		medline.append(NEW_LINE);
		return medline.toString();
	}

	public String getArticleRefworks() {
		StringBuilder refworks = new StringBuilder();

		refworks.append(NEW_LINE);
		refworks.append(NEW_LINE);
		refworks.append(NEW_LINE);
		refworks.append("RT " + "Article");
		refworks.append(NEW_LINE);
		refworks.append("TI " + citationDTO.getArtifactTitle());
		refworks.append(NEW_LINE);
		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			for (Author author : citationDTO.getArtifactAuthor()) {
				if (!StringUtils.isBlank(author.getFname())) {
					refworks.append("A1 " + author.getFname() + " " + author.getLname());
				} else {
					refworks.append("A1 " + author.getLname());
				}
			}
		}
		refworks.append(NEW_LINE);
		refworks.append("DP " + "");
		refworks.append(NEW_LINE);
		refworks.append("JT " + citationDTO.getTitle());
		refworks.append(NEW_LINE);
		refworks.append("VI " + citationDTO.getVolume());
		refworks.append(NEW_LINE);
		if (!StringUtils.isEmpty(citationDTO.getIssueNumber())) {
			refworks.append("IP " + citationDTO.getIssueNumber());
			refworks.append(NEW_LINE);
		}
		refworks.append("PG " + citationDTO.getFirstPage() + "-" + citationDTO.getLastPage());
		refworks.append(NEW_LINE);
		refworks.append("AID " + citationDTO.getArtifactDoi());
		refworks.append(NEW_LINE);
		return refworks.toString();
	}

	private String getChapterEndNoteRis() {
		StringBuilder ris = new StringBuilder();

		ris.append("TY - " + "CHAP");
		ris.append(NEW_LINE);
		ris.append("PY - " + citationDTO.getPublicationYear());
		ris.append(NEW_LINE);
		ris.append("SN - " + citationDTO.getIssnISBN());
		ris.append(NEW_LINE);
		ris.append("T2 - " + citationDTO.getTitle());
		ris.append(NEW_LINE);
		ris.append("SE - ");

		if (CollectionUtils.isNotEmpty(citationDTO.getMainContributors())) {
			for (Contributor contributor : citationDTO.getMainContributors()) {
				ris.append(NEW_LINE);
				ris.append("A2 - ");
				if (!StringUtils.isBlank(contributor.getLastName())) {
					ris.append(contributor.getLastName());
				}
				if (!StringUtils.isBlank(contributor.getFirstName())) {
					ris.append(" " + contributor.getFirstName());
				}
				if (!StringUtils.isBlank(contributor.getMiddleName())) {
					ris.append(" " + contributor.getMiddleName());
				}
			}
		}
		ris.append(NEW_LINE);
		ris.append("DO - " + citationDTO.getArtifactDoi());
		ris.append(NEW_LINE);
		ris.append("TI - " + citationDTO.getArtifactTitle());
		ris.append(NEW_LINE);
		ris.append("UR - https://doi.org/" + citationDTO.getArtifactDoi());
		ris.append(NEW_LINE);
		ris.append("PB - " + citationDTO.getPublisherName());
		ris.append(NEW_LINE);
		ris.append("DA - " + citationDTO.getPublicationYear() + "/01/01");

		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			for (Author author : citationDTO.getArtifactAuthor()) {
				ris.append(NEW_LINE);
				ris.append("AU - ");
				if (!StringUtils.isBlank(author.getLname())) {
					ris.append(author.getLname());
				}
				if (!StringUtils.isBlank(author.getFname())) {
					ris.append(" " + author.getFname());
				}
				if (!StringUtils.isBlank(author.getMname())) {
					ris.append(" " + author.getMname());
				}
			}
		}

		ris.append(NEW_LINE);
		ris.append("SP - ");
		ris.append(NEW_LINE);
		ris.append("LA - English");
		ris.append(NEW_LINE);
		ris.append("ER - ");
		return ris.toString();
	}

	private String getChapterBibTex() {
		StringBuilder bibTex = new StringBuilder();

		bibTex.append("@incollection{");
		bibTex.append(NEW_LINE);
		bibTex.append("year={" + citationDTO.getPublicationYear() + "},");
		bibTex.append(NEW_LINE);
		bibTex.append("isbn={" + citationDTO.getIssnISBN() + "},");
		bibTex.append(NEW_LINE);
		bibTex.append("booktitle={" + citationDTO.getTitle() + "},");
		bibTex.append(NEW_LINE);

		if (CollectionUtils.isNotEmpty(citationDTO.getMainContributors())) {
			bibTex.append("editor={");
			for (Contributor contributor : citationDTO.getMainContributors()) {
				if (!StringUtils.isBlank(contributor.getLastName())) {
					bibTex.append(contributor.getLastName());
				}
				if (!StringUtils.isBlank(contributor.getFirstName())) {
					bibTex.append(" " + contributor.getFirstName());
				}
				if (!StringUtils.isBlank(contributor.getMiddleName())) {
					bibTex.append(" " + contributor.getMiddleName());
				}
				bibTex.append(",");
			}
			bibTex.append("},");
		}

		bibTex.append(NEW_LINE);
		bibTex.append("doi={" + citationDTO.getArtifactDoi() + "},");
		bibTex.append(NEW_LINE);
		bibTex.append("title={" + citationDTO.getArtifactTitle() + "},");
		bibTex.append(NEW_LINE);
		bibTex.append("url={https://doi.org/" + citationDTO.getArtifactDoi() + "},");
		bibTex.append(NEW_LINE);
		bibTex.append("publisher={" + citationDTO.getPublisherName() + "},");
		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			bibTex.append("author={");
			for (Author author : citationDTO.getArtifactAuthor()) {
				if (!StringUtils.isBlank(author.getLname())) {
					bibTex.append(author.getLname());
				}
				if (!StringUtils.isBlank(author.getFname())) {
					bibTex.append(" " + author.getFname());
				}
				if (!StringUtils.isBlank(author.getMname())) {
					bibTex.append(" " + author.getMname());
				}
				bibTex.append(",");
			}
			bibTex.append("},");
		}
		bibTex.append(NEW_LINE);
		//TODO Get chapter pages 
		bibTex.append("pages={},");
		bibTex.append(NEW_LINE);
		bibTex.append("language={English},");

		bibTex.append(NEW_LINE);
		bibTex.append("}");
		return bibTex.toString();
	}

	private String getChapterPlainText() {
		StringBuilder textOnly = new StringBuilder();

		textOnly.append("%0 BOOK");
		textOnly.append(NEW_LINE);
		textOnly.append("%D " + citationDTO.getPublicationYear());
		textOnly.append(NEW_LINE);
		textOnly.append("%@ " + citationDTO.getTitle());

		if (CollectionUtils.isNotEmpty(citationDTO.getMainContributors())) {
			for (Contributor contributor : citationDTO.getMainContributors()) {
				textOnly.append(NEW_LINE);
				textOnly.append("%E");
				if (!StringUtils.isBlank(contributor.getLastName())) {
					textOnly.append(" " + contributor.getLastName());
				}
				if (!StringUtils.isBlank(contributor.getFirstName())) {
					textOnly.append(" " + contributor.getFirstName());
				}
				if (!StringUtils.isBlank(contributor.getMiddleName())) {
					textOnly.append(" " + contributor.getMiddleName());
				}
			}
		}
		textOnly.append(NEW_LINE);
		textOnly.append("%R " + citationDTO.getArtifactDoi());
		textOnly.append(NEW_LINE);
		textOnly.append("%T " + citationDTO.getArtifactTitle());
		textOnly.append(NEW_LINE);
		textOnly.append("%U https://doi.org/" + citationDTO.getArtifactDoi());
		textOnly.append(NEW_LINE);
		textOnly.append("%I " + citationDTO.getPublisherName());
		textOnly.append(NEW_LINE);
		textOnly.append("%8 " + citationDTO.getPublicationYear() + "/01/01");
		textOnly.append(NEW_LINE);
		if (CollectionUtils.isNotEmpty(citationDTO.getArtifactAuthor())) {
			for (Author author : citationDTO.getArtifactAuthor()) {
				textOnly.append(NEW_LINE);
				textOnly.append("%E");
				if (!StringUtils.isBlank(author.getLname())) {
					textOnly.append(" " + author.getLname());
				}
				if (!StringUtils.isBlank(author.getFname())) {
					textOnly.append(" " + author.getFname());
				}
				if (!StringUtils.isBlank(author.getMname())) {
					textOnly.append(" " + author.getMname());
				}
			}
		}

		textOnly.append(NEW_LINE);
		textOnly.append("%P ");
		textOnly.append(NEW_LINE);
		textOnly.append("%G English");
		return textOnly.toString();
	}

}